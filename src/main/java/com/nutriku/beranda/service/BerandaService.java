package com.nutriku.beranda.service;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.service.AnakService;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.beranda.dto.RingkasanBeranda;
import com.nutriku.common.exception.AksesDitolakException;
import com.nutriku.jadwal.dto.ItemPengingat;
import com.nutriku.jadwal.service.JadwalService;
import com.nutriku.laporan.dto.JenisGrafik;
import com.nutriku.laporan.dto.LaporanPertumbuhan;
import com.nutriku.laporan.entity.PenilaianRisiko;
import com.nutriku.laporan.service.LaporanService;
import com.nutriku.menu.dto.KriteriaMenu;
import com.nutriku.menu.entity.Menu;
import com.nutriku.menu.service.RekomendasiMenuService;
import com.nutriku.pengukuran.entity.Pengukuran;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * Merangkum data beranda orang tua dari fitur pengukuran, laporan, jadwal, dan menu.
 */
@Service
@Transactional(readOnly = true)
public class BerandaService {

    /** Jumlah pengingat terdekat yang ditampilkan. */
    public static final int JUMLAH_PENGINGAT = 3;

    private final AnakService anakService;
    private final UserRepository userRepository;
    private final LaporanService laporanService;
    private final JadwalService jadwalService;
    private final RekomendasiMenuService rekomendasiMenuService;
    private final Clock clock;

    /**
     * @param anakService            cek kepemilikan anak
     * @param userRepository         data orang tua
     * @param laporanService         data grafik dan penilaian
     * @param jadwalService          pengingat terdekat
     * @param rekomendasiMenuService menu yang cocok untuk anak
     * @param clock                  waktu sekarang
     */
    public BerandaService(AnakService anakService, UserRepository userRepository, LaporanService laporanService,
                          JadwalService jadwalService, RekomendasiMenuService rekomendasiMenuService, Clock clock) {
        this.anakService = anakService;
        this.userRepository = userRepository;
        this.laporanService = laporanService;
        this.jadwalService = jadwalService;
        this.rekomendasiMenuService = rekomendasiMenuService;
        this.clock = clock;
    }

    /**
     * @param email  email orang tua
     * @param anakId id anak aktif
     * @return ringkasan beranda
     */
    public RingkasanBeranda ringkasan(String email, Long anakId) {
        Anak anak = anakService.cariMilik(anakId, email);
        OrangTua orangTua = userRepository.findByEmail(email)
                .filter(OrangTua.class::isInstance).map(OrangTua.class::cast)
                .orElseThrow(AksesDitolakException::new);
        LocalDate hariIni = LocalDate.now(clock);

        int tahun = laporanService.daftarTahun(anakId, email).getFirst();
        LaporanPertumbuhan grafik = laporanService.buatLaporan(anakId, email, JenisGrafik.TINGGI, 6, tahun);
        Pengukuran terakhir = anak.getPengukuranTerakhir().orElse(null);
        PenilaianRisiko penilaian = terakhir == null ? null : terakhir.getPenilaian();

        List<ItemPengingat> pengingat = jadwalService.semuaPengingat(orangTua, LocalDateTime.now(clock)).stream()
                .limit(JUMLAH_PENGINGAT).toList();
        int usiaBulan = anak.hitungUsiaBulan(hariIni);
        Menu menu = pilihMenuHariIni(rekomendasiMenuService
                .rekomendasikan(KriteriaMenu.untukBalita(anak.getJenisKelamin(), usiaBulan)).values().stream()
                .flatMap(Collection::stream).toList(), hariIni);

        return new RingkasanBeranda(anak.getUsiaTeks(hariIni),
                terakhir == null ? null : terakhir.getBeratBadan(),
                terakhir == null ? null : terakhir.getTinggiBadan(),
                penilaian == null ? null : penilaian.getZTbU(),
                penilaian == null ? null : penilaian.getStatus(),
                penilaian == null ? null : penilaian.getSaran(),
                terakhir == null ? null : terakhir.getTanggalUkur(),
                grafik.label(), grafik.dataTinggi(), grafik.minus2Sd(), pengingat, menu);
    }

    /**
     * Memilih satu menu secara bergiliran per hari, agar menu beranda berganti setiap hari.
     *
     * @param cocok   menu yang cocok untuk anak
     * @param hariIni tanggal hari ini
     * @return menu hari ini, null jika daftar kosong
     */
    static Menu pilihMenuHariIni(List<Menu> cocok, LocalDate hariIni) {
        return cocok.isEmpty() ? null : cocok.get(hariIni.getDayOfYear() % cocok.size());
    }
}
