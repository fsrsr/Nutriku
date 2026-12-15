package com.nutriku.jadwal.service;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.service.AnakService;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.common.exception.AksesDitolakException;
import com.nutriku.common.exception.DataTidakDitemukanException;
import com.nutriku.common.util.FormatUtil;
import com.nutriku.jadwal.dto.HariKalender;
import com.nutriku.jadwal.dto.ItemPengingat;
import com.nutriku.jadwal.dto.JadwalForm;
import com.nutriku.jadwal.dto.RingkasanJadwal;
import com.nutriku.jadwal.entity.Jadwal;
import com.nutriku.jadwal.entity.JadwalImunisasi;
import com.nutriku.jadwal.entity.JadwalPosyandu;
import com.nutriku.jadwal.entity.KategoriReminder;
import com.nutriku.jadwal.entity.LogPengingat;
import com.nutriku.jadwal.entity.Pengulangan;
import com.nutriku.jadwal.entity.Reminder;
import com.nutriku.jadwal.entity.ReminderBerulang;
import com.nutriku.jadwal.entity.ReminderSekali;
import com.nutriku.jadwal.repository.JadwalRepository;
import com.nutriku.jadwal.repository.LogPengingatRepository;
import com.nutriku.jadwal.repository.ReminderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Logika bisnis jadwal kesehatan anak dan pengingat orang tua (F-07).
 * Memeriksa kepemilikan data di setiap operasi, menggabungkan {@link Jadwal} serta {@link Reminder}
 * secara polimorfik melalui {@link Reminder#hitungWaktuBerikutnya(LocalDateTime)},
 * dan memproses pengingat jatuh tempo secara idempoten melalui {@link LogPengingat}.
 */
@Service
@Transactional
public class JadwalService {

    private static final Logger LOG = LoggerFactory.getLogger(JadwalService.class);

    private static final Comparator<ItemPengingat> URUT_WAKTU = Comparator
            .comparing(ItemPengingat::waktu)
            .thenComparing(ItemPengingat::judul);

    private static final Comparator<ItemPengingat> URUT_HALAMAN = Comparator
            .comparing(ItemPengingat::aktif).reversed()
            .thenComparing(ItemPengingat::waktu)
            .thenComparing(ItemPengingat::judul);

    private final JadwalRepository jadwalRepository;
    private final ReminderRepository reminderRepository;
    private final LogPengingatRepository logPengingatRepository;
    private final UserRepository userRepository;
    private final AnakService anakService;
    private final Clock clock;

    /**
     * @param jadwalRepository       repository jadwal
     * @param reminderRepository     repository pengingat
     * @param logPengingatRepository repository catatan pemrosesan pengingat
     * @param userRepository         repository pengguna
     * @param anakService            layanan data anak (untuk cek kepemilikan anak)
     * @param clock                  jam aplikasi zona Asia/Jakarta
     */
    public JadwalService(JadwalRepository jadwalRepository,
                         ReminderRepository reminderRepository,
                         LogPengingatRepository logPengingatRepository,
                         UserRepository userRepository,
                         AnakService anakService,
                         Clock clock) {
        this.jadwalRepository = jadwalRepository;
        this.reminderRepository = reminderRepository;
        this.logPengingatRepository = logPengingatRepository;
        this.userRepository = userRepository;
        this.anakService = anakService;
        this.clock = clock;
    }

    /**
     * Memeriksa aturan domain dasar pada form sebelum disimpan.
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
     * Memvalidasi seluruh aturan domain pada form jadwal atau pengingat
     * dan mengembalikan peta field ke pesan kesalahan.
     *
     * @param form data form
     * @return peta field -> pesan kesalahan (kosong jika semua valid)
     */
    public Map<String, String> validasiLengkap(JadwalForm form) {
        Map<String, String> galat = new LinkedHashMap<>();
        String kodeKategori = normalisasiKode(form.getKategori());

        if (kodeKategori.isEmpty()) {
            galat.put("kategori", "Kategori wajib dipilih.");
            return galat;
        }

        boolean isJadwal = JadwalForm.KATEGORI_POSYANDU.equals(kodeKategori)
                || JadwalForm.KATEGORI_IMUNISASI.equals(kodeKategori);

        if (isJadwal) {
            if (form.getAnakId() == null) {
                galat.put("anakId", "Pilih anak untuk jadwal Posyandu atau Imunisasi.");
            }
            if (JadwalForm.KATEGORI_IMUNISASI.equals(kodeKategori)
                    && form.getDosisKe() != null && form.getDosisKe() < 1) {
                galat.put("dosisKe", "Urutan dosis minimal 1.");
            }
            return galat;
        }

        try {
            KategoriReminder.valueOf(kodeKategori);
        } catch (IllegalArgumentException e) {
            galat.put("kategori", "Kategori jadwal tidak dikenali.");
            return galat;
        }

        String pola = normalisasiKode(form.getPengulangan());
        if (!pola.isEmpty() && !JadwalForm.PENGULANGAN_SEKALI.equals(pola)) {
            try {
                Pengulangan.valueOf(pola);
            } catch (IllegalArgumentException e) {
                galat.put("pengulangan", "Pola pengulangan tidak valid.");
            }
        }
        return galat;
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
        String kodeKategori = normalisasiKode(form.getKategori());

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
     * Mencari satu jadwal dan memastikan jadwal tersebut milik orang tua yang login.
     *
     * @param id    id jadwal
     * @param email email orang tua yang login
     * @return entity jadwal lengkap dengan relasi anak
     * @throws DataTidakDitemukanException jika jadwal tidak ditemukan
     * @throws AksesDitolakException       jika jadwal milik orang lain
     */
    @Transactional(readOnly = true)
    public Jadwal cariJadwalMilik(Long id, String email) {
        Jadwal jadwal = jadwalRepository.findDetailById(id)
                .orElseThrow(() -> new DataTidakDitemukanException("Jadwal", id));
        if (!cariOrangTua(email).memiliki(jadwal.getAnak())) {
            throw new AksesDitolakException("Jadwal ini bukan milik Anda.");
        }
        return jadwal;
    }

    /**
     * Mencari satu pengingat dan memastikan pengingat tersebut milik orang tua yang login.
     *
     * @param id    id pengingat
     * @param email email orang tua yang login
     * @return entity pengingat lengkap dengan pemilik dan anak (jika ada)
     * @throws DataTidakDitemukanException jika pengingat tidak ditemukan
     * @throws AksesDitolakException       jika pengingat milik orang lain
     */
    @Transactional(readOnly = true)
    public Reminder cariReminderMilik(Long id, String email) {
        Reminder reminder = reminderRepository.findDetailById(id)
                .orElseThrow(() -> new DataTidakDitemukanException("Pengingat", id));
        if (!Objects.equals(reminder.getPemilik().getId(), cariOrangTua(email).getId())) {
            throw new AksesDitolakException("Pengingat ini bukan milik Anda.");
        }
        return reminder;
    }

    /**
     * Memperbarui jadwal Posyandu atau Imunisasi milik orang tua yang login.
     *
     * @param id    id jadwal yang diubah
     * @param form  data form baru
     * @param email email orang tua yang login
     * @return jadwal yang telah diperbarui
     */
    public Jadwal ubahJadwal(Long id, JadwalForm form, String email) {
        Jadwal jadwal = cariJadwalMilik(id, email);
        Anak anak = wajibAnakMilik(form.getAnakId(), email);

        jadwal.setAnak(anak);
        jadwal.setTanggal(form.getTanggal());
        jadwal.setJam(form.getJam());
        jadwal.setLokasi(form.getLokasi());
        jadwal.setCatatan(form.getCatatan());

        if (jadwal instanceof JadwalPosyandu posyandu) {
            posyandu.setNamaKegiatan(form.getJudul());
        } else if (jadwal instanceof JadwalImunisasi imun) {
            imun.setJudul(form.getJudul());
            imun.setJenisImunisasi(form.getJenisImunisasi());
            imun.setDosisKe(form.getDosisKe());
        } else {
            jadwal.setJudul(form.getJudul());
        }
        return jadwalRepository.save(jadwal);
    }

    /**
     * Memperbarui pengingat milik orang tua yang login, termasuk perubahan kategori
     * dan pola pengulangan (antara Sekali dan Berulang Harian/Mingguan/Bulanan).
     *
     * @param id    id pengingat yang diubah
     * @param form  data form baru
     * @param email email orang tua yang login
     * @return pengingat yang telah diperbarui
     */
    public Reminder ubahReminder(Long id, JadwalForm form, String email) {
        Reminder lama = cariReminderMilik(id, email);
        OrangTua pemilik = lama.getPemilik();
        KategoriReminder kategori = parseKategoriReminder(normalisasiKode(form.getKategori()));
        Anak anak = form.getAnakId() == null ? null : anakService.cariMilik(form.getAnakId(), email);
        String pola = normalisasiKode(form.getPengulangan());
        boolean jadiSekali = pola.isEmpty() || JadwalForm.PENGULANGAN_SEKALI.equals(pola);

        if (jadiSekali && lama instanceof ReminderSekali) {
            perbaruiAtributUmumReminder(lama, anak, form, kategori);
            return reminderRepository.save(lama);
        }
        if (!jadiSekali && lama instanceof ReminderBerulang berulang) {
            Pengulangan pengulanganBaru = parsePengulangan(pola);
            perbaruiAtributUmumReminder(berulang, anak, form, kategori);
            berulang.setPengulangan(pengulanganBaru);
            return reminderRepository.save(berulang);
        }

        // Ganti tipe turunan (Sekali <-> Berulang): buat instance turunan target dengan status sama
        boolean statusAktifLama = lama.isAktif();
        Reminder baru = jadiSekali
                ? new ReminderSekali(pemilik, anak, form.getJudul(), kategori, form.getTanggal(), form.getJam())
                : new ReminderBerulang(pemilik, anak, form.getJudul(), kategori,
                        form.getTanggal(), form.getJam(), parsePengulangan(pola));
        if (!statusAktifLama) {
            baru.nonaktifkan();
        }
        hapusLogReminder(lama.getId());
        reminderRepository.delete(lama);
        reminderRepository.flush();
        return reminderRepository.save(baru);
    }

    /**
     * Mengaktifkan atau menonaktifkan pengingat milik orang tua yang login.
     * Pengingat sekali yang waktunya sudah berlalu tidak dapat diaktifkan kembali
     * sebelum tanggal dan jamnya diperbarui ke waktu mendatang.
     *
     * @param id    id pengingat
     * @param email email orang tua yang login
     * @return status aktif terbaru (true jika aktif, false jika nonaktif)
     */
    public boolean toggleAktifReminder(Long id, String email) {
        Reminder reminder = cariReminderMilik(id, email);
        if (reminder.isAktif()) {
            reminder.nonaktifkan();
        } else {
            LocalDateTime sekarang = LocalDateTime.now(clock);
            if (reminder instanceof ReminderSekali && reminder.getWaktuAwal().isBefore(sekarang)) {
                throw new IllegalArgumentException(
                        "Pengingat sekali yang sudah lewat tidak dapat diaktifkan kembali. "
                                + "Ubah tanggal dan jam ke waktu mendatang terlebih dahulu.");
            }
            reminder.aktifkan();
        }
        reminderRepository.save(reminder);
        return reminder.isAktif();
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
        Jadwal jadwal = cariJadwalMilik(id, email);
        jadwalRepository.delete(jadwal);
    }

    /**
     * Menghapus pengingat beserta catatan pemrosesannya milik orang tua yang login.
     *
     * @param id    id pengingat
     * @param email email orang tua yang login
     * @throws DataTidakDitemukanException jika pengingat tidak ditemukan
     * @throws AksesDitolakException       jika pengingat milik orang lain
     */
    public void hapusReminder(Long id, String email) {
        Reminder reminder = cariReminderMilik(id, email);
        hapusLogReminder(reminder.getId());
        reminderRepository.delete(reminder);
    }

    private void hapusLogReminder(Long reminderId) {
        List<LogPengingat> logs = logPengingatRepository.findTerbaruByReminderId(reminderId);
        if (!logs.isEmpty()) {
            logPengingatRepository.deleteAll(logs);
            logPengingatRepository.flush();
        }
    }

    /**
     * Memeriksa seluruh pengingat aktif terhadap waktu sekarang, mencatat pengingat jatuh tempo
     * secara idempoten agar tidak terjadi pemrosesan ganda, dan memperbarui status pengingat
     * (menonaktifkan {@link ReminderSekali} setelah diproses, menjaga {@link ReminderBerulang}
     * tetap aktif untuk jadwal berikutnya).
     *
     * @return jumlah pengingat yang baru diproses pada siklus ini
     */
    public int prosesReminderJatuhTempo() {
        return prosesReminderJatuhTempo(LocalDateTime.now(clock));
    }

    /**
     * Memeriksa dan memproses seluruh pengingat aktif terhadap waktu acuan {@code sekarang}.
     * Dipakai oleh {@link ReminderScheduler} dan dapat dipanggil langsung pada pengujian.
     *
     * @param sekarang waktu acuan pemeriksaan
     * @return jumlah pengingat yang baru diproses
     */
    public int prosesReminderJatuhTempo(LocalDateTime sekarang) {
        if (sekarang == null) {
            return 0;
        }
        int diproses = 0;
        List<Reminder> aktifList = reminderRepository.findAllAktif();
        for (Reminder reminder : aktifList) {
            Optional<LocalDateTime> waktuKejadian = reminder.waktuJatuhTempoSaat(sekarang);
            if (waktuKejadian.isEmpty()) {
                continue;
            }
            LocalDateTime waktuJatuhTempo = waktuKejadian.get();
            if (logPengingatRepository.existsByReminderIdAndWaktuJatuhTempo(reminder.getId(), waktuJatuhTempo)) {
                continue;
            }

            String pesan = susunPesanNotifikasi(reminder, waktuJatuhTempo);
            try {
                logPengingatRepository.saveAndFlush(
                        new LogPengingat(reminder, waktuJatuhTempo, sekarang, pesan));
            } catch (DataIntegrityViolationException e) {
                // Pengaman ganda jika kejadian yang sama sudah dicatat oleh eksekusi paralel
                LOG.debug("Kejadian reminder id={} pada {} sudah tercatat, dilewati.",
                        reminder.getId(), waktuJatuhTempo);
                continue;
            }

            if (reminder instanceof ReminderSekali) {
                reminder.nonaktifkan();
                reminderRepository.save(reminder);
                LOG.info("Reminder sekali diproses dan dinonaktifkan: id={}, judul='{}', waktu={}",
                        reminder.getId(), reminder.getJudul(), waktuJatuhTempo);
            } else if (reminder instanceof ReminderBerulang berulang) {
                LocalDateTime berikutnya = berulang.hitungWaktuBerikutnya(waktuJatuhTempo.plusSeconds(1))
                        .orElse(null);
                LOG.info("Reminder berulang ({}) diproses: id={}, judul='{}', jatuhTempo={}, berikutnya={}",
                        berulang.getPengulangan(), reminder.getId(), reminder.getJudul(),
                        waktuJatuhTempo, berikutnya);
            }
            diproses++;
        }
        return diproses;
    }

    /**
     * Mengambil notifikasi pengingat in-app yang belum dibaca milik orang tua yang login.
     *
     * @param email email orang tua yang login
     * @return daftar notifikasi belum dibaca berurutan terbaru
     */
    @Transactional(readOnly = true)
    public List<LogPengingat> notifikasiBelumDibaca(String email) {
        OrangTua orangTua = cariOrangTua(email);
        return logPengingatRepository.findBelumDibacaByPemilikId(orangTua.getId());
    }

    /**
     * Menandai satu notifikasi pengingat sudah dibaca oleh pemiliknya.
     *
     * @param logId id log pengingat
     * @param email email orang tua yang login
     */
    public void tandaiNotifikasiDibaca(Long logId, String email) {
        LogPengingat log = logPengingatRepository.findDetailById(logId)
                .orElseThrow(() -> new DataTidakDitemukanException("Notifikasi pengingat", logId));
        if (!Objects.equals(log.getReminder().getPemilik().getId(), cariOrangTua(email).getId())) {
            throw new AksesDitolakException("Notifikasi ini bukan milik Anda.");
        }
        log.tandaiDibaca();
        logPengingatRepository.save(log);
    }

    /**
     * Menandai seluruh notifikasi pengingat milik orang tua yang login sudah dibaca.
     *
     * @param email email orang tua yang login
     */
    public void tandaiSemuaNotifikasiDibaca(String email) {
        OrangTua orangTua = cariOrangTua(email);
        List<LogPengingat> belumDibaca = logPengingatRepository.findBelumDibacaByPemilikId(orangTua.getId());
        for (LogPengingat log : belumDibaca) {
            log.tandaiDibaca();
        }
        logPengingatRepository.saveAll(belumDibaca);
    }

    /**
     * Mengambil riwayat pemrosesan scheduler untuk satu pengingat milik orang tua yang login.
     *
     * @param reminderId id pengingat
     * @param email      email orang tua yang login
     * @return daftar riwayat pemrosesan berurutan terbaru
     */
    @Transactional(readOnly = true)
    public List<LogPengingat> riwayatProsesReminder(Long reminderId, String email) {
        cariReminderMilik(reminderId, email);
        return logPengingatRepository.findTerbaruByReminderId(reminderId);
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
                hasil.add(keItem(jadwal, false, false));
            }
        }
        for (Reminder reminder : reminderRepository.findAktifByPemilikId(orangTua.getId())) {
            reminder.hitungWaktuBerikutnya(dari)
                    .ifPresent(waktu -> hasil.add(keItem(reminder, waktu, false,
                            dari != null && reminder.isJatuhTempo(dari))));
        }
        hasil.sort(URUT_WAKTU);
        return hasil;
    }

    /**
     * Mengembalikan seluruh jadwal dan pengingat milik orang tua untuk halaman Jadwal &amp; Pengingat.
     *
     * @param email email orang tua yang login
     * @return daftar gabungan jadwal dan pengingat
     */
    @Transactional(readOnly = true)
    public List<ItemPengingat> daftarPengingatHalaman(String email) {
        return daftarPengingatHalaman(email, "semua", null, null);
    }

    /**
     * Mengembalikan daftar jadwal dan/atau pengingat dengan dukungan filter tab, filter anak,
     * dan filter tanggal tertentu. Pengingat nonaktif/selesai tetap disertakan agar dapat
     * dikelola dan diaktifkan kembali.
     *
     * @param email         email orang tua yang login
     * @param tab           "semua", "jadwal", atau "reminder"
     * @param anakId        id anak untuk memfilter, boleh null untuk semua anak
     * @param filterTanggal tanggal tertentu dari klik kalender, boleh null
     * @return daftar item gabungan sesuai filter
     */
    @Transactional(readOnly = true)
    public List<ItemPengingat> daftarPengingatHalaman(String email, String tab,
                                                      Long anakId, LocalDate filterTanggal) {
        OrangTua orangTua = cariOrangTua(email);
        if (anakId != null) {
            anakService.cariMilik(anakId, email);
        }
        String tabBersih = normalisasiTab(tab);
        LocalDateTime sekarang = LocalDateTime.now(clock);
        LocalDate hariIni = sekarang.toLocalDate();
        List<ItemPengingat> hasil = new ArrayList<>();

        if (!"reminder".equals(tabBersih)) {
            List<Jadwal> jadwalList = anakId != null
                    ? jadwalRepository.findByOrangTuaIdAndAnakIdOrderByWaktuAsc(orangTua.getId(), anakId)
                    : jadwalRepository.findByOrangTuaIdOrderByWaktuAsc(orangTua.getId());
            for (Jadwal jadwal : jadwalList) {
                if (filterTanggal != null && !filterTanggal.equals(jadwal.getTanggal())) {
                    continue;
                }
                boolean sudahLewat = jadwal.isSudahLewat(sekarang);
                boolean hariIniSama = hariIni.equals(jadwal.getTanggal());
                hasil.add(keItem(jadwal, sudahLewat, hariIniSama && !sudahLewat));
            }
        }

        if (!"jadwal".equals(tabBersih)) {
            for (Reminder reminder : reminderRepository.findAllByPemilikIdOrderByWaktuAsc(orangTua.getId())) {
                if (anakId != null && (reminder.getAnak() == null
                        || !Objects.equals(anakId, reminder.getAnak().getId()))) {
                    continue;
                }
                if (filterTanggal != null) {
                    if (reminder.isAktif()) {
                        if (!reminder.isJatuhTempoPada(filterTanggal)) {
                            continue;
                        }
                        LocalDateTime waktuHari = LocalDateTime.of(filterTanggal, reminder.getJam());
                        hasil.add(keItem(reminder, waktuHari,
                                waktuHari.isBefore(sekarang), reminder.isJatuhTempo(sekarang)));
                    } else if (filterTanggal.equals(reminder.getTanggal())) {
                        hasil.add(keItem(reminder, reminder.getWaktuAwal(),
                                reminder.getWaktuAwal().isBefore(sekarang), false));
                    }
                    continue;
                }

                if (!reminder.isAktif()) {
                    hasil.add(keItem(reminder, reminder.getWaktuAwal(),
                            reminder.getWaktuAwal().isBefore(sekarang), false));
                    continue;
                }

                boolean jatuhTempo = reminder.isJatuhTempo(sekarang);
                Optional<LocalDateTime> berikutnya = reminder.hitungWaktuBerikutnya(sekarang);
                if (berikutnya.isPresent()) {
                    hasil.add(keItem(reminder, berikutnya.get(), false, jatuhTempo));
                } else {
                    hasil.add(keItem(reminder, reminder.getWaktuAwal(), true, jatuhTempo));
                }
            }
        }

        hasil.sort(URUT_HALAMAN);
        return hasil;
    }

    /**
     * Menghitung ringkasan KPI untuk kartu statistik di halaman Jadwal &amp; Pengingat.
     *
     * @param email email orang tua yang login
     * @return ringkasan jumlah jadwal, reminder aktif, jatuh tempo hari ini, dan lewat/nonaktif
     */
    @Transactional(readOnly = true)
    public RingkasanJadwal ringkasanHalaman(String email) {
        OrangTua orangTua = cariOrangTua(email);
        LocalDateTime sekarang = LocalDateTime.now(clock);
        List<Jadwal> semuaJadwal = jadwalRepository.findByOrangTuaIdOrderByWaktuAsc(orangTua.getId());
        List<Reminder> semuaReminder = reminderRepository.findAllByPemilikIdOrderByWaktuAsc(orangTua.getId());

        int totalJadwal = semuaJadwal.size();
        int reminderAktif = (int) semuaReminder.stream().filter(Reminder::isAktif).count();
        int jatuhTempoHariIni = pengingatHariIni(orangTua).size();
        int jadwalLewat = (int) semuaJadwal.stream().filter(j -> j.isSudahLewat(sekarang)).count();
        int reminderSelesai = (int) semuaReminder.stream()
                .filter(r -> !r.isAktif() || r.hitungWaktuBerikutnya(sekarang).isEmpty())
                .count();

        return new RingkasanJadwal(totalJadwal, reminderAktif, jatuhTempoHariIni, jadwalLewat + reminderSelesai);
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
                boolean sudahLewat = jadwal.isSudahLewat(sekarang);
                hasil.add(keItem(jadwal, sudahLewat, !sudahLewat));
            }
        }
        for (Reminder reminder : reminderRepository.findAktifByPemilikId(orangTua.getId())) {
            if (reminder.isJatuhTempoPada(hariIni)) {
                LocalDateTime waktuHariIni = LocalDateTime.of(hariIni, reminder.getJam());
                hasil.add(keItem(reminder, waktuHariIni,
                        waktuHariIni.isBefore(sekarang), reminder.isJatuhTempo(sekarang)));
            }
        }
        hasil.sort(URUT_WAKTU);
        return hasil;
    }

    /**
     * Menyusun sel-sel kalender bulanan (Minggu sampai Sabtu) tanpa filter anak/tanggal.
     *
     * @param email email orang tua yang login
     * @param bulan bulan dan tahun yang ditampilkan
     * @return daftar sel kalender termasuk sel pengisi sebelum tanggal 1
     */
    @Transactional(readOnly = true)
    public List<HariKalender> buatKalender(String email, YearMonth bulan) {
        return buatKalender(email, bulan, null, null);
    }

    /**
     * Menyusun sel-sel kalender bulanan (Minggu sampai Sabtu) dengan penanda hari ini,
     * titik pada tanggal yang memiliki jadwal/pengingat aktif (opsional difilter per anak),
     * dan penanda tanggal yang sedang dipilih.
     *
     * @param email          email orang tua yang login
     * @param bulan          bulan dan tahun yang ditampilkan
     * @param anakId         id anak untuk memfilter titik kalender, boleh null
     * @param tanggalDipilih tanggal yang sedang dipilih sebagai filter, boleh null
     * @return daftar sel kalender termasuk sel pengisi sebelum tanggal 1
     */
    @Transactional(readOnly = true)
    public List<HariKalender> buatKalender(String email, YearMonth bulan,
                                           Long anakId, LocalDate tanggalDipilih) {
        OrangTua orangTua = cariOrangTua(email);
        if (anakId != null) {
            anakService.cariMilik(anakId, email);
        }
        LocalDate hariIni = LocalDate.now(clock);
        Set<Integer> tanggalBerjadwal = kumpulkanTanggalBerjadwal(orangTua.getId(), bulan, anakId);

        List<HariKalender> sel = new ArrayList<>();
        int kolomAwal = bulan.atDay(1).getDayOfWeek().getValue() % 7; // Minggu = 0
        for (int i = 0; i < kolomAwal; i++) {
            sel.add(HariKalender.kosong());
        }
        int jumlahHari = bulan.lengthOfMonth();
        for (int d = 1; d <= jumlahHari; d++) {
            LocalDate tanggal = bulan.atDay(d);
            sel.add(new HariKalender(d, tanggal.equals(hariIni),
                    tanggalBerjadwal.contains(d), tanggal, tanggal.equals(tanggalDipilih)));
        }
        return sel;
    }

    private Set<Integer> kumpulkanTanggalBerjadwal(Long orangTuaId, YearMonth bulan, Long anakId) {
        Set<Integer> hasil = new HashSet<>();
        List<Jadwal> jadwalList = anakId != null
                ? jadwalRepository.findByOrangTuaIdAndAnakIdOrderByWaktuAsc(orangTuaId, anakId)
                : jadwalRepository.findByOrangTuaIdOrderByWaktuAsc(orangTuaId);
        for (Jadwal jadwal : jadwalList) {
            if (YearMonth.from(jadwal.getTanggal()).equals(bulan)) {
                hasil.add(jadwal.getTanggal().getDayOfMonth());
            }
        }
        List<Reminder> reminders = reminderRepository.findAktifByPemilikId(orangTuaId);
        int jumlahHari = bulan.lengthOfMonth();
        for (int d = 1; d <= jumlahHari; d++) {
            LocalDate tanggal = bulan.atDay(d);
            for (Reminder reminder : reminders) {
                if (anakId != null && (reminder.getAnak() == null
                        || !Objects.equals(anakId, reminder.getAnak().getId()))) {
                    continue;
                }
                if (reminder.isJatuhTempoPada(tanggal)) {
                    hasil.add(d);
                    break;
                }
            }
        }
        return hasil;
    }

    private void perbaruiAtributUmumReminder(Reminder reminder, Anak anak,
                                             JadwalForm form, KategoriReminder kategori) {
        reminder.setAnak(anak);
        reminder.setJudul(form.getJudul());
        reminder.setKategori(kategori);
        reminder.setTanggal(form.getTanggal());
        reminder.setJam(form.getJam());
    }

    private Reminder buatReminder(OrangTua pemilik, Anak anak, JadwalForm form, KategoriReminder kategori) {
        String pola = normalisasiKode(form.getPengulangan());
        if (pola.isEmpty() || JadwalForm.PENGULANGAN_SEKALI.equals(pola)) {
            return new ReminderSekali(pemilik, anak, form.getJudul(), kategori, form.getTanggal(), form.getJam());
        }
        Pengulangan pengulangan = parsePengulangan(pola);
        return new ReminderBerulang(pemilik, anak, form.getJudul(), kategori,
                form.getTanggal(), form.getJam(), pengulangan);
    }

    private ItemPengingat keItem(Jadwal jadwal, boolean sudahLewat, boolean jatuhTempo) {
        String namaAnak = jadwal.getAnak() == null ? null : jadwal.getAnak().getNama();
        String namaTampil = jadwal instanceof JadwalPosyandu posyandu
                ? posyandu.getNamaKegiatan() : jadwal.getJudul();
        return new ItemPengingat(
                namaTampil,
                jadwal.getJenis(),
                jadwal.getWaktu(),
                namaAnak,
                jadwal.getId(),
                ItemPengingat.SUMBER_JADWAL,
                susunKeteranganJadwal(jadwal),
                jadwal.getIkon(),
                sudahLewat,
                true,
                jatuhTempo);
    }

    private ItemPengingat keItem(Reminder reminder, LocalDateTime waktu,
                                 boolean sudahLewat, boolean jatuhTempo) {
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
                sudahLewat,
                reminder.isAktif(),
                jatuhTempo);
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

    private String susunPesanNotifikasi(Reminder reminder, LocalDateTime waktuJatuhTempo) {
        StringBuilder sb = new StringBuilder();
        sb.append("Pengingat ").append(reminder.getKategori().getLabel())
                .append(": ").append(reminder.getJudul());
        if (reminder.getAnak() != null) {
            sb.append(" (").append(reminder.getAnak().getNama()).append(")");
        }
        sb.append(" pukul ")
                .append(String.format(FormatUtil.LOCALE_ID, "%02d.%02d",
                        waktuJatuhTempo.getHour(), waktuJatuhTempo.getMinute()));
        return sb.toString();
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

    private String normalisasiKode(String teks) {
        return teks == null ? "" : teks.strip().toUpperCase(Locale.ROOT);
    }

    private String normalisasiTab(String tab) {
        if ("jadwal".equalsIgnoreCase(tab)) {
            return "jadwal";
        }
        if ("reminder".equalsIgnoreCase(tab)) {
            return "reminder";
        }
        return "semua";
    }

    private OrangTua cariOrangTua(String email) {
        return userRepository.findByEmail(email)
                .filter(OrangTua.class::isInstance)
                .map(OrangTua.class::cast)
                .orElseThrow(AksesDitolakException::new);
    }
}
