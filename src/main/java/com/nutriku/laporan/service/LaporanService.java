package com.nutriku.laporan.service;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.anak.service.AnakService;
import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.common.exception.AksesDitolakException;
import com.nutriku.common.exception.DataTidakDitemukanException;
import com.nutriku.common.util.FormatUtil;
import com.nutriku.laporan.dto.JenisGrafik;
import com.nutriku.laporan.dto.KunjunganForm;
import com.nutriku.laporan.dto.LaporanPertumbuhan;
import com.nutriku.laporan.dto.RingkasanAnakDipantau;
import com.nutriku.laporan.entity.IndikatorWho;
import com.nutriku.laporan.entity.KunjunganKader;
import com.nutriku.laporan.entity.PenilaianRisiko;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.laporan.repository.KunjunganKaderRepository;
import com.nutriku.laporan.repository.PemantauanRepository;
import com.nutriku.pengukuran.entity.Pengukuran;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Laporan pertumbuhan anak (F-06) dan pemantauan anak berisiko oleh kader (F-15).
 */
@Service
@Transactional(readOnly = true)
public class LaporanService {

    private final AnakService anakService;
    private final TabelWho tabelWho;
    private final PemantauanRepository pemantauanRepository;
    private final KunjunganKaderRepository kunjunganRepository;
    private final UserRepository userRepository;
    private final FormatUtil formatUtil;
    private final Clock clock;

    /**
     * @param anakService          cek kepemilikan anak
     * @param tabelWho             tabel WHO untuk garis median dan -2 SD
     * @param pemantauanRepository query pengukuran terakhir tiap anak
     * @param kunjunganRepository  rencana kunjungan kader
     * @param userRepository       pencarian akun kader
     * @param formatUtil           format tanggal label grafik
     * @param clock                waktu sekarang
     */
    public LaporanService(AnakService anakService, TabelWho tabelWho, PemantauanRepository pemantauanRepository,
                          KunjunganKaderRepository kunjunganRepository, UserRepository userRepository,
                          FormatUtil formatUtil, Clock clock) {
        this.anakService = anakService;
        this.tabelWho = tabelWho;
        this.pemantauanRepository = pemantauanRepository;
        this.kunjunganRepository = kunjunganRepository;
        this.userRepository = userRepository;
        this.formatUtil = formatUtil;
        this.clock = clock;
    }

    /**
     * Menyusun data grafik dan kartu status untuk anak milik orang tua yang login.
     *
     * @param anakId       id anak
     * @param email        email orang tua
     * @param jenis        jenis grafik
     * @param rentangBulan 6 atau 12 bulan terakhir pada tahun terpilih
     * @param tahun        tahun pengukuran
     * @return data laporan
     */
    public LaporanPertumbuhan buatLaporan(Long anakId, String email, JenisGrafik jenis, int rentangBulan, int tahun) {
        Anak anak = anakService.cariMilik(anakId, email);
        List<Pengukuran> periode = pilihPeriode(anak.getPengukuranList(), rentangBulan, tahun);
        JenisKelamin jk = anak.getJenisKelamin();

        List<String> label = new ArrayList<>();
        List<Double> tinggi = new ArrayList<>();
        List<Double> berat = new ArrayList<>();
        List<Double> median = new ArrayList<>();
        List<Double> minus2Sd = new ArrayList<>();
        for (Pengukuran p : periode) {
            label.add(formatUtil.tanggal(p.getTanggalUkur()));
            if (jenis.isTinggi()) {
                int usia = p.getUsiaBulanSaatUkur();
                tinggi.add(p.getTinggiBadan());
                median.add(satuDesimal(tabelWho.median(IndikatorWho.TB_U, jk, usia)));
                minus2Sd.add(satuDesimal(tabelWho.batasMinus2Sd(IndikatorWho.TB_U, jk, usia)));
            }
            if (jenis.isBerat()) {
                berat.add(p.getBeratBadan());
            }
        }
        Pengukuran terakhir = anak.getPengukuranTerakhir().orElse(null);
        PenilaianRisiko penilaian = terakhir == null ? null : terakhir.getPenilaian();
        return new LaporanPertumbuhan(label, tinggi, berat, median, minus2Sd, penilaian,
                terakhir == null ? null : terakhir.getTanggalUkur());
    }

    /**
     * Tahun yang punya data pengukuran, terbaru dulu. Tahun ini jika belum ada pengukuran.
     *
     * @param anakId id anak
     * @param email  email orang tua
     * @return daftar tahun
     */
    public List<Integer> daftarTahun(Long anakId, String email) {
        Anak anak = anakService.cariMilik(anakId, email);
        List<Integer> tahun = anak.getPengukuranList().stream()
                .map(p -> p.getTanggalUkur().getYear()).distinct()
                .sorted(Comparator.reverseOrder()).toList();
        return tahun.isEmpty() ? List.of(LocalDate.now(clock).getYear()) : tahun;
    }

    /**
     * Pengukuran dalam tahun terpilih, dibatasi rentang bulan sebelum pengukuran terakhir tahun itu.
     *
     * @param semua        semua pengukuran anak
     * @param rentangBulan jumlah bulan
     * @param tahun        tahun
     * @return pengukuran urut tanggal naik
     */
    static List<Pengukuran> pilihPeriode(List<Pengukuran> semua, int rentangBulan, int tahun) {
        List<Pengukuran> padaTahun = semua.stream()
                .filter(p -> p.getTanggalUkur().getYear() == tahun)
                .sorted(Comparator.comparing(Pengukuran::getTanggalUkur))
                .toList();
        if (padaTahun.isEmpty()) {
            return padaTahun;
        }
        LocalDate batas = padaTahun.getLast().getTanggalUkur().minusMonths(rentangBulan);
        return padaTahun.stream().filter(p -> p.getTanggalUkur().isAfter(batas)).toList();
    }

    /**
     * Status terakhir semua anak yang pernah diukur (dipakai juga dashboard admin).
     *
     * @return ringkasan tiap anak
     */
    public List<RingkasanAnakDipantau> ringkasanSemuaAnak() {
        LocalDate hariIni = LocalDate.now(clock);
        return pemantauanRepository.pengukuranTerakhirTiapAnak().stream()
                .filter(p -> p.getPenilaian() != null)
                .map(p -> {
                    Anak a = p.getAnak();
                    return new RingkasanAnakDipantau(a.getId(), a.getNama(), a.getOrangTua().getRw(),
                            a.getUsiaTeks(hariIni), a.getJenisKelamin(), a.getOrangTua().getNama(),
                            a.getOrangTua().getNoHp(), p.getTanggalUkur(), p.getBeratBadan(), p.getTinggiBadan(),
                            p.getPenilaian().getZTbU(), p.getPenilaian().getStatus());
                })
                .toList();
    }

    /**
     * Anak berstatus Waspada atau Berisiko untuk halaman Pantau.
     *
     * @param status   filter status (WASPADA atau BERISIKO), null untuk semua
     * @param kataKunci cari nama anak atau orang tua, boleh kosong
     * @param urutNaik true: z-score terendah dulu
     * @return daftar terfilter
     */
    public List<RingkasanAnakDipantau> daftarAnakDipantau(StatusGizi status, String kataKunci, boolean urutNaik) {
        return saring(ringkasanSemuaAnak(), status, kataKunci, urutNaik);
    }

    /**
     * Logika filter pantau, dipisah agar bisa diuji tanpa database.
     *
     * @param semua     ringkasan semua anak
     * @param status    filter status, null untuk Waspada dan Berisiko
     * @param kataKunci cari nama anak atau orang tua
     * @param urutNaik  urutan z-score
     * @return daftar terfilter dan terurut
     */
    static List<RingkasanAnakDipantau> saring(List<RingkasanAnakDipantau> semua, StatusGizi status,
                                              String kataKunci, boolean urutNaik) {
        String cari = kataKunci == null ? "" : kataKunci.strip().toLowerCase(Locale.ROOT);
        Comparator<RingkasanAnakDipantau> urut = Comparator.comparingDouble(RingkasanAnakDipantau::zTbU);
        return semua.stream()
                .filter(r -> r.status() != StatusGizi.NORMAL)
                .filter(r -> status == null || r.status() == status)
                .filter(r -> cari.isEmpty() || (r.nama() + " " + r.namaOrangTua()).toLowerCase(Locale.ROOT).contains(cari))
                .sorted(urutNaik ? urut : urut.reversed())
                .toList();
    }

    /**
     * Detail satu anak di halaman Pantau.
     *
     * @param anakId id anak
     * @return ringkasan anak
     * @throws DataTidakDitemukanException jika anak tidak ada atau belum diukur
     */
    public RingkasanAnakDipantau detailDipantau(Long anakId) {
        return ringkasanSemuaAnak().stream()
                .filter(r -> r.id().equals(anakId))
                .findFirst()
                .orElseThrow(() -> new DataTidakDitemukanException("Data pantauan anak tidak ditemukan."));
    }

    /**
     * @param anakId id anak
     * @return rencana kunjungan anak, terbaru dulu
     */
    public List<KunjunganKader> daftarKunjungan(Long anakId) {
        return kunjunganRepository.findByAnak_IdOrderByTanggalRencanaDesc(anakId);
    }

    /**
     * Menyimpan rencana kunjungan kader.
     *
     * @param anakId     id anak
     * @param emailAdmin email kader yang login
     * @param form       tanggal dan catatan
     */
    @Transactional
    public void jadwalkanKunjungan(Long anakId, String emailAdmin, KunjunganForm form) {
        Pengukuran terakhir = pemantauanRepository.pengukuranTerakhirTiapAnak().stream()
                .filter(p -> p.getAnak().getId().equals(anakId))
                .findFirst()
                .orElseThrow(() -> new DataTidakDitemukanException("Data pantauan anak tidak ditemukan."));
        Admin admin = userRepository.findByEmail(emailAdmin)
                .filter(Admin.class::isInstance)
                .map(Admin.class::cast)
                .orElseThrow(() -> new AksesDitolakException("Hanya kader yang dapat menjadwalkan kunjungan."));
        String catatan = form.getCatatan() == null || form.getCatatan().isBlank() ? null : form.getCatatan().strip();
        kunjunganRepository.save(new KunjunganKader(terakhir.getAnak(), admin, form.getTanggalRencana(), catatan));
    }

    private static double satuDesimal(double x) {
        return Math.round(x * 10) / 10.0;
    }
}
