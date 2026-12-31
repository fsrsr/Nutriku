package com.nutriku.pengukuran.service;

import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.entity.JenisKelamin;
import com.nutriku.anak.service.AnakService;
import com.nutriku.laporan.entity.PenilaianRisiko;
import com.nutriku.laporan.entity.StatusGizi;
import com.nutriku.laporan.service.PenghitungRisiko;
import com.nutriku.pengukuran.dto.PengukuranForm;
import com.nutriku.pengukuran.entity.Pengukuran;
import com.nutriku.pengukuran.repository.PengukuranRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit test PengukuranService menggunakan Mockito.
 */
@ExtendWith(MockitoExtension.class)
class PengukuranServiceTest {

    private static final Long ANAK_ID = 1L;
    private static final String EMAIL = "siti.rahma@nutriku.id";
    private static final LocalDate HARI_INI = LocalDate.of(2026, 11, 29);

    @Mock
    private PengukuranRepository pengukuranRepository;

    @Mock
    private AnakService anakService;

    @Mock
    private ObjectProvider<PenghitungRisiko> penghitungRisikoProvider;

    @Mock
    private PenghitungRisiko penghitungRisiko;

    private PengukuranService pengukuranService;
    private Anak anak;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(
                HARI_INI.atStartOfDay(ZoneId.of("Asia/Jakarta")).toInstant(),
                ZoneId.of("Asia/Jakarta"));

        pengukuranService = new PengukuranService(
                pengukuranRepository, anakService, penghitungRisikoProvider, clock);

        anak = new Anak("Aisyah", LocalDate.of(2024, 1, 15), JenisKelamin.PEREMPUAN);
        when(anakService.cariMilik(ANAK_ID, EMAIL)).thenReturn(anak);
    }

    @Test
    void tambahMemanggilPenghitungRisikoSebelumMenyimpan() {
        PengukuranForm form = buatForm(HARI_INI);
        when(penghitungRisikoProvider.getIfAvailable()).thenReturn(penghitungRisiko);
        when(penghitungRisiko.hitung(any(Pengukuran.class))).thenAnswer(invocation -> {
            Pengukuran p = invocation.getArgument(0);
            return new PenilaianRisiko(
                    p, p.getUsiaBulanSaatUkur(), -0.5, 0.0, null,
                    StatusGizi.NORMAL, StatusGizi.NORMAL.saranDefault());
        });
        when(pengukuranRepository.save(any(Pengukuran.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Pengukuran tersimpan = pengukuranService.tambah(form, EMAIL);

        ArgumentCaptor<Pengukuran> captor = ArgumentCaptor.forClass(Pengukuran.class);
        InOrder urutan = inOrder(penghitungRisiko, pengukuranRepository);
        urutan.verify(penghitungRisiko).hitung(captor.capture());
        urutan.verify(pengukuranRepository).save(tersimpan);

        assertSame(tersimpan, captor.getValue());
        assertSame(anak, tersimpan.getAnak());
        assertEquals(HARI_INI, tersimpan.getTanggalUkur());
        assertNotNull(tersimpan.getPenilaian());
        assertSame(tersimpan, tersimpan.getPenilaian().getPengukuran());
        assertEquals(34, tersimpan.getUsiaBulanSaatUkur());
    }

    @Test
    void menolakTanggalPengukuranDiMasaDepan() {
        PengukuranForm form = buatForm(HARI_INI.plusDays(1));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> pengukuranService.tambah(form, EMAIL));

        assertEquals("Tanggal pengukuran tidak boleh di masa depan.", error.getMessage());
        verifyNoInteractions(penghitungRisikoProvider, penghitungRisiko);
        verify(pengukuranRepository, never()).save(any(Pengukuran.class));
    }

    @Test
    void menolakTanggalPengukuranSebelumTanggalLahirAnak() {
        PengukuranForm form = buatForm(LocalDate.of(2024, 1, 14));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> pengukuranService.tambah(form, EMAIL));

        assertEquals(
                "Tanggal pengukuran tidak boleh sebelum tanggal lahir anak.",
                error.getMessage());
        verifyNoInteractions(penghitungRisikoProvider, penghitungRisiko);
        verify(pengukuranRepository, never()).save(any(Pengukuran.class));
    }

    private PengukuranForm buatForm(LocalDate tanggalUkur) {
        PengukuranForm form = new PengukuranForm();
        form.setAnakId(ANAK_ID);
        form.setTanggalUkur(tanggalUkur);
        form.setBeratBadan(new BigDecimal("11.4"));
        form.setTinggiBadan(new BigDecimal("86.5"));
        form.setCatatan("Pengukuran rutin");
        return form;
    }
}
