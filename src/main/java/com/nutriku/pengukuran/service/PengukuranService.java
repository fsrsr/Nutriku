package com.nutriku.pengukuran.service;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.service.AnakService;
import com.nutriku.common.exception.AksesDitolakException;
import com.nutriku.common.exception.DataTidakDitemukanException;
import com.nutriku.laporan.service.PenghitungRisiko;
import com.nutriku.pengukuran.dto.PengukuranForm;
import com.nutriku.pengukuran.entity.Pengukuran;
import com.nutriku.pengukuran.repository.PengukuranRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Logika bisnis pencatatan dan pengelolaan pengukuran anak.
 */
@Service
@Transactional
public class PengukuranService {

    private final PengukuranRepository pengukuranRepository;
    private final AnakService anakService;
    private final ObjectProvider<PenghitungRisiko> penghitungRisikoProvider;
    private final Clock clock;

    public PengukuranService(
            PengukuranRepository pengukuranRepository,
            AnakService anakService,
            ObjectProvider<PenghitungRisiko> penghitungRisikoProvider,
            Clock clock) {

        this.pengukuranRepository = pengukuranRepository;
        this.anakService = anakService;
        this.penghitungRisikoProvider = penghitungRisikoProvider;
        this.clock = clock;
    }

    /**
     * Mengambil riwayat pengukuran milik anak tertentu.
     *
     * @param anakId    ID anak
     * @param tanggal   filter tanggal, boleh null
     * @param kataKunci filter catatan, boleh null
     * @param email     email orang tua yang login
     * @return daftar riwayat pengukuran
     */
    @Transactional(readOnly = true)
    public List<Pengukuran> daftarRiwayat(
            Long anakId, LocalDate tanggal, String kataKunci, String email) {

        anakService.cariMilik(anakId, email);

        String filter = kataKunci == null || kataKunci.isBlank()
                ? null : kataKunci.strip();

        return pengukuranRepository.cariRiwayat(anakId, tanggal, filter);
    }

    /**
     * Menyimpan pengukuran baru dan melakukan penilaian risiko.
     *
     * @param form  data formulir pengukuran
     * @param email email orang tua yang login
     * @return pengukuran yang berhasil disimpan
     */
    public Pengukuran tambah(PengukuranForm form, String email) {

        Anak anak = anakService.cariMilik(form.getAnakId(), email);
        LocalDate tanggalUkur = form.getTanggalUkur();
        LocalDate hariIni = LocalDate.now(clock);

        if (tanggalUkur.isAfter(hariIni)) {
            throw new IllegalArgumentException(
                    "Tanggal pengukuran tidak boleh di masa depan.");
        }

        if (tanggalUkur.isBefore(anak.getTanggalLahir())) {
            throw new IllegalArgumentException(
                    "Tanggal pengukuran tidak boleh sebelum tanggal lahir anak.");
        }

        String catatan = form.getCatatan() == null
                ? null : form.getCatatan().strip();

        if (catatan != null && catatan.isEmpty()) {
            catatan = null;
        }

        if (catatan != null && catatan.length() > 200) {
            throw new IllegalArgumentException(
                    "Catatan pengukuran maksimal 200 karakter.");
        }

        Pengukuran pengukuran = new Pengukuran(
                tanggalUkur,
                form.getBeratBadan().doubleValue(),
                form.getTinggiBadan().doubleValue(),
                catatan
        );

        anak.tambahPengukuran(pengukuran);

        PenghitungRisiko penghitungRisiko =
                penghitungRisikoProvider.getIfAvailable();

        if (penghitungRisiko == null) {
            throw new IllegalStateException(
                    "Implementasi PenghitungRisiko belum tersedia. "
                    + "Gunakan profil stub untuk pengujian sementara.");
        }

        pengukuran.nilai(penghitungRisiko);

        return pengukuranRepository.save(pengukuran);
    }

    /**
     * Menghapus pengukuran setelah memastikan data anak milik pengguna.
     *
     * @param id    ID pengukuran
     * @param email email orang tua yang login
     */
    public void hapus(Long id, String email) {

        Pengukuran pengukuran = pengukuranRepository.findById(id)
                .orElseThrow(() ->
                        new DataTidakDitemukanException("Pengukuran", id));

        Long anakId = pengukuran.getAnak().getId();

        anakService.cariMilik(anakId, email);

        pengukuranRepository.delete(pengukuran);
    }
}
