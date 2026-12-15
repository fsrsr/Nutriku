package com.nutriku.jadwal.service;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.service.AnakService;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.common.exception.AksesDitolakException;
import com.nutriku.common.exception.DataTidakDitemukanException;
import com.nutriku.jadwal.dto.HariKalender;
import com.nutriku.jadwal.dto.ItemPengingat;
import com.nutriku.jadwal.dto.JadwalForm;
import com.nutriku.jadwal.entity.Jadwal;
import com.nutriku.jadwal.entity.JadwalImunisasi;
import com.nutriku.jadwal.entity.JadwalPosyandu;
import com.nutriku.jadwal.entity.KategoriReminder;
import com.nutriku.jadwal.entity.Pengulangan;
import com.nutriku.jadwal.entity.Reminder;
import com.nutriku.jadwal.entity.ReminderBerulang;
import com.nutriku.jadwal.entity.ReminderSekali;
import com.nutriku.jadwal.repository.JadwalRepository;
import com.nutriku.jadwal.repository.ReminderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Logika bisnis jadwal kesehatan anak dan pengingat orang tua (F-07).
 * Memeriksa kepemilikan data di setiap operasi dan menggabungkan {@link Jadwal} serta {@link Reminder}
 * secara polimorfik melalui {@link Reminder#hitungWaktuBerikutnya(LocalDateTime)}.
 */
@Service
@Transactional
public class JadwalService {

    private static final Comparator<ItemPengingat> URUT_WAKTU = Comparator
            .comparing(ItemPengingat::waktu)
            .thenComparing(ItemPengingat::judul);

    private final JadwalRepository jadwalRepository;
    private final ReminderRepository reminderRepository;
    private final UserRepository userRepository;
    private final AnakService anakService;
    private final Clock clock;

    /**
     * @param jadwalRepository   repository jadwal
     * @param reminderRepository repository pengingat
     * @param userRepository     repository pengguna
     * @param anakService        layanan data anak (untuk cek kepemilikan anak)
     * @param clock              jam aplikasi zona Asia/Jakarta
     */
    public JadwalService(JadwalRepository jadwalRepository, ReminderRepository reminderRepository,
                         UserRepository userRepository, AnakService anakService, Clock clock) {
        this.jadwalRepository = jadwalRepository;
        this.reminderRepository = reminderRepository;
        this.userRepository = userRepository;
        this.anakService = anakService;
        this.clock = clock;
    }

    /**
     * Memeriksa aturan domain tambahan pada form sebelum disimpan.
     *
     * @param form data form jadwal/pengingat
     * @return pesan kesalahan pada field anakId, atau kosong jika valid
     */
    public Optional<String> validasiAturan(JadwalForm form) {
        if (form.isKategoriJadwal() && form.getAnakId() == null) {
            return Optional.of("Pilih anak untuk jadwal Posyandu atau Imunisasi.");
        }
        return Optional.empty();
    }

    /**
     * Menyimpan jadwal atau pengingat baru dari satu form terpadu.
     * Kategori Posyandu/Imunisasi disimpan sebagai turunan {@link Jadwal},
     * sedangkan kategori lain disimpan sebagai {@link ReminderSekali} atau {@link ReminderBerulang}.
     *
     * @param form  data form yang sudah tervalidasi
     * @param email email orang tua yang login
     */
    public void simpan(JadwalForm form, String email) {
        OrangTua pemilik = cariOrangTua(email);
        String kodeKategori = form.getKategori() == null
                ? "" : form.getKategori().strip().toUpperCase(Locale.ROOT);

        if (JadwalForm.KATEGORI_POSYANDU.equals(kodeKategori)) {
            Anak anak = wajibAnakMilik(form.getAnakId(), email);
            Jadwal jadwal = new JadwalPosyandu(anak, form.getJudul(), form.getTanggal(), form.getJam(),
                    form.getLokasi(), form.getCatatan());
            jadwalRepository.save(jadwal);
            return;
        }
        if (JadwalForm.KATEGORI_IMUNISASI.equals(kodeKategori)) {
            Anak anak = wajibAnakMilik(form.getAnakId(), email);
            Jadwal jadwal = new JadwalImunisasi(anak, form.getJudul(), form.getTanggal(), form.getJam(),
                    form.getLokasi(), form.getCatatan(), form.getJenisImunisasi(), form.getDosisKe());
            jadwalRepository.save(jadwal);
            return;
        }

        KategoriReminder kategori = parseKategoriReminder(kodeKategori);
        Anak anak = form.getAnakId() == null ? null : anakService.cariMilik(form.getAnakId(), email);
        Reminder reminder = buatReminder(pemilik, anak, form, kategori);
        reminderRepository.save(reminder);
    }

    /**
     * Menghapus jadwal milik orang tua yang login.
     *
     * @param id    id jadwal
     * @param email email orang tua yang login
     * @throws DataTidakDitemukanException jika jadwal tidak ditemukan
     * @throws AksesDitolakException       jika jadwal milik orang lain
     */
    public void hapusJadwal(Long id, String email) {
        Jadwal jadwal = jadwalRepository.findDetailById(id)
                .orElseThrow(() -> new DataTidakDitemukanException("Jadwal", id));
        if (!cariOrangTua(email).memiliki(jadwal.getAnak())) {
            throw new AksesDitolakException("Jadwal ini bukan milik Anda.");
        }
        jadwalRepository.delete(jadwal);
    }

    /**
     * Menghapus pengingat milik orang tua yang login.
     *
     * @param id    id pengingat
     * @param email email orang tua yang login
     * @throws DataTidakDitemukanException jika pengingat tidak ditemukan
     * @throws AksesDitolakException       jika pengingat milik orang lain
     */
    public void hapusReminder(Long id, String email) {
        Reminder reminder = reminderRepository.findDetailById(id)
                .orElseThrow(() -> new DataTidakDitemukanException("Pengingat", id));
        if (!Objects.equals(reminder.getPemilik().getId(), cariOrangTua(email).getId())) {
            throw new AksesDitolakException("Pengingat ini bukan milik Anda.");
        }
        reminderRepository.delete(reminder);
    }

    /**
     * Menggabungkan jadwal dan pengingat aktif yang belum lewat mulai dari waktu acuan {@code dari},
     * diurutkan dari waktu paling dekat. Dipakai di beranda dan ringkasan pengingat mendatang.
     *
     * @param orangTua pemilik jadwal dan pengingat
     * @param dari     waktu acuan (inklusif)
     * @return daftar pengingat mendatang berurutan waktu
     */
    @Transactional(readOnly = true)
    public List<ItemPengingat> semuaPengingat(OrangTua orangTua, LocalDateTime dari) {
        List<ItemPengingat> hasil = new ArrayList<>();
        for (Jadwal jadwal : jadwalRepository.findByOrangTuaIdOrderByWaktuAsc(orangTua.getId())) {
            if (dari == null || !jadwal.isSudahLewat(dari)) {
                hasil.add(keItem(jadwal, false));
            }
        }
        for (Reminder reminder : reminderRepository.findAktifByPemilikId(orangTua.getId())) {
            reminder.hitungWaktuBerikutnya(dari)
                    .ifPresent(waktu -> hasil.add(keItem(reminder, waktu, false)));
        }
        hasil.sort(URUT_WAKTU);
        return hasil;
    }

    /**
     * Mengembalikan seluruh jadwal dan pengingat aktif untuk halaman Jadwal &amp; Pengingat,
     * berurutan tanggal. Pengingat berulang menampilkan waktu kejadian berikutnya dari sekarang,
     * sedangkan jadwal atau pengingat sekali yang sudah lewat tetap ditampilkan agar dapat dikelola.
     *
     * @param email email orang tua yang login
     * @return daftar gabungan jadwal dan pengingat berurutan waktu
     */
    @Transactional(readOnly = true)
    public List<ItemPengingat> daftarPengingatHalaman(String email) {
        OrangTua orangTua = cariOrangTua(email);
        LocalDateTime sekarang = LocalDateTime.now(clock);
        List<ItemPengingat> hasil = new ArrayList<>();

        for (Jadwal jadwal : jadwalRepository.findByOrangTuaIdOrderByWaktuAsc(orangTua.getId())) {
            hasil.add(keItem(jadwal, jadwal.isSudahLewat(sekarang)));
        }
        for (Reminder reminder : reminderRepository.findAktifByPemilikId(orangTua.getId())) {
            Optional<LocalDateTime> berikutnya = reminder.hitungWaktuBerikutnya(sekarang);
            if (berikutnya.isPresent()) {
                hasil.add(keItem(reminder, berikutnya.get(), false));
            } else {
                hasil.add(keItem(reminder, reminder.getWaktuAwal(), true));
            }
        }
        hasil.sort(URUT_WAKTU);
        return hasil;
    }

    /**
     * Mengambil jadwal dan pengingat yang jatuh tempo hari ini untuk ikon lonceng topbar.
     *
     * @param orangTua pemilik jadwal dan pengingat
     * @return daftar pengingat hari ini berurutan jam
     */
    @Transactional(readOnly = true)
    public List<ItemPengingat> pengingatHariIni(OrangTua orangTua) {
        LocalDate hariIni = LocalDate.now(clock);
        LocalDateTime sekarang = LocalDateTime.now(clock);
        List<ItemPengingat> hasil = new ArrayList<>();

        for (Jadwal jadwal : jadwalRepository.findByOrangTuaIdOrderByWaktuAsc(orangTua.getId())) {
            if (hariIni.equals(jadwal.getTanggal())) {
                hasil.add(keItem(jadwal, jadwal.isSudahLewat(sekarang)));
            }
        }
        for (Reminder reminder : reminderRepository.findAktifByPemilikId(orangTua.getId())) {
            if (reminder.isJatuhTempoPada(hariIni)) {
                LocalDateTime waktuHariIni = LocalDateTime.of(hariIni, reminder.getJam());
                hasil.add(keItem(reminder, waktuHariIni, waktuHariIni.isBefore(sekarang)));
            }
        }
        hasil.sort(URUT_WAKTU);
        return hasil;
    }

    /**
     * Menyusun sel-sel kalender bulanan (Minggu sampai Sabtu) dengan penanda hari ini
     * dan titik pada tanggal yang memiliki jadwal atau pengingat aktif.
     *
     * @param email email orang tua yang login
     * @param bulan bulan dan tahun yang ditampilkan
     * @return daftar sel kalender termasuk sel pengisi sebelum tanggal 1
     */
    @Transactional(readOnly = true)
    public List<HariKalender> buatKalender(String email, YearMonth bulan) {
        OrangTua orangTua = cariOrangTua(email);
        LocalDate hariIni = LocalDate.now(clock);
        Set<Integer> tanggalBerjadwal = kumpulkanTanggalBerjadwal(orangTua.getId(), bulan);

        List<HariKalender> sel = new ArrayList<>();
        int kolomAwal = bulan.atDay(1).getDayOfWeek().getValue() % 7; // Minggu = 0
        for (int i = 0; i < kolomAwal; i++) {
            sel.add(HariKalender.kosong());
        }
        int jumlahHari = bulan.lengthOfMonth();
        for (int d = 1; d <= jumlahHari; d++) {
            LocalDate tanggal = bulan.atDay(d);
            sel.add(new HariKalender(d, tanggal.equals(hariIni), tanggalBerjadwal.contains(d)));
        }
        return sel;
    }

    private Set<Integer> kumpulkanTanggalBerjadwal(Long orangTuaId, YearMonth bulan) {
        Set<Integer> hasil = new HashSet<>();
        for (Jadwal jadwal : jadwalRepository.findByOrangTuaIdOrderByWaktuAsc(orangTuaId)) {
            if (YearMonth.from(jadwal.getTanggal()).equals(bulan)) {
                hasil.add(jadwal.getTanggal().getDayOfMonth());
            }
        }
        List<Reminder> reminders = reminderRepository.findAktifByPemilikId(orangTuaId);
        int jumlahHari = bulan.lengthOfMonth();
        for (int d = 1; d <= jumlahHari; d++) {
            LocalDate tanggal = bulan.atDay(d);
            for (Reminder reminder : reminders) {
                if (reminder.isJatuhTempoPada(tanggal)) {
                    hasil.add(d);
                    break;
                }
            }
        }
        return hasil;
    }

    private Reminder buatReminder(OrangTua pemilik, Anak anak, JadwalForm form, KategoriReminder kategori) {
        String pola = form.getPengulangan() == null
                ? JadwalForm.PENGULANGAN_SEKALI
                : form.getPengulangan().strip().toUpperCase(Locale.ROOT);
        if (pola.isEmpty() || JadwalForm.PENGULANGAN_SEKALI.equals(pola)) {
            return new ReminderSekali(pemilik, anak, form.getJudul(), kategori, form.getTanggal(), form.getJam());
        }
        Pengulangan pengulangan = parsePengulangan(pola);
        return new ReminderBerulang(pemilik, anak, form.getJudul(), kategori,
                form.getTanggal(), form.getJam(), pengulangan);
    }

    private ItemPengingat keItem(Jadwal jadwal, boolean sudahLewat) {
        String namaAnak = jadwal.getAnak() == null ? null : jadwal.getAnak().getNama();
        return new ItemPengingat(
                jadwal.getJudul(),
                jadwal.getJenis(),
                jadwal.getWaktu(),
                namaAnak,
                jadwal.getId(),
                ItemPengingat.SUMBER_JADWAL,
                susunKeteranganJadwal(jadwal),
                jadwal.getIkon(),
                sudahLewat);
    }

    private ItemPengingat keItem(Reminder reminder, LocalDateTime waktu, boolean sudahLewat) {
        String namaAnak = reminder.getAnak() == null ? null : reminder.getAnak().getNama();
        return new ItemPengingat(
                reminder.getJudul(),
                reminder.getKategori().getLabel(),
                waktu,
                namaAnak,
                reminder.getId(),
                ItemPengingat.SUMBER_REMINDER,
                reminder.getKeteranganPola(),
                reminder.getKategori().getIkon(),
                sudahLewat);
    }

    private String susunKeteranganJadwal(Jadwal jadwal) {
        List<String> bagian = new ArrayList<>();
        if (jadwal instanceof JadwalImunisasi imun) {
            if (imun.getJenisImunisasi() != null) {
                String info = imun.getDosisKe() != null
                        ? imun.getJenisImunisasi() + " (Dosis ke-" + imun.getDosisKe() + ")"
                        : imun.getJenisImunisasi();
                bagian.add(info);
            } else if (imun.getDosisKe() != null) {
                bagian.add("Dosis ke-" + imun.getDosisKe());
            }
        }
        if (jadwal.getLokasi() != null) {
            bagian.add(jadwal.getLokasi());
        }
        return bagian.isEmpty() ? null : String.join(" • ", bagian);
    }

    private Anak wajibAnakMilik(Long anakId, String email) {
        if (anakId == null) {
            throw new IllegalArgumentException("Pilih anak untuk jadwal Posyandu atau Imunisasi.");
        }
        return anakService.cariMilik(anakId, email);
    }

    private KategoriReminder parseKategoriReminder(String kode) {
        try {
            return KategoriReminder.valueOf(kode);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Kategori jadwal tidak dikenali.");
        }
    }

    private Pengulangan parsePengulangan(String kode) {
        try {
            return Pengulangan.valueOf(kode);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Pola pengulangan tidak valid.");
        }
    }

    private OrangTua cariOrangTua(String email) {
        return userRepository.findByEmail(email)
                .filter(OrangTua.class::isInstance)
                .map(OrangTua.class::cast)
                .orElseThrow(AksesDitolakException::new);
    }
}
