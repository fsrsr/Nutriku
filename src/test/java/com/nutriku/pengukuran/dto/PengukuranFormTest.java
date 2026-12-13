package com.nutriku.pengukuran.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Menguji validasi data formulir pengukuran anak.
 */
class PengukuranFormTest {

    private static ValidatorFactory validatorFactory;
    private Validator validator;

    @BeforeAll
    static void siapkanValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
    }

    @AfterAll
    static void tutupValidator() {
        validatorFactory.close();
    }

    @BeforeEach
    void setUp() {
        validator = validatorFactory.getValidator();
    }

    /** Menguji data pengukuran dengan nilai yang valid. */
    @Test
    void menerimaDataValid() {
        PengukuranForm form = buatFormValid();

        assertTrue(validator.validate(form).isEmpty());
    }

    /** Menguji penolakan berat badan di bawah batas minimum. */
    @Test
    void menolakBeratBadanDiBawahMinimum() {
        PengukuranForm form = buatFormValid();
        form.setBeratBadan(new BigDecimal("1.9"));

        assertFalse(validator.validate(form).isEmpty());
    }

    /** Menguji penolakan berat badan di atas batas maksimum. */
    @Test
    void menolakBeratBadanDiAtasMaksimum() {
        PengukuranForm form = buatFormValid();
        form.setBeratBadan(new BigDecimal("40.1"));

        assertFalse(validator.validate(form).isEmpty());
    }

    /** Menguji penolakan tinggi badan di bawah batas minimum. */
    @Test
    void menolakTinggiBadanDiBawahMinimum() {
        PengukuranForm form = buatFormValid();
        form.setTinggiBadan(new BigDecimal("39.9"));

        assertFalse(validator.validate(form).isEmpty());
    }

    /** Menguji penolakan tinggi badan di atas batas maksimum. */
    @Test
    void menolakTinggiBadanDiAtasMaksimum() {
        PengukuranForm form = buatFormValid();
        form.setTinggiBadan(new BigDecimal("130.1"));

        assertFalse(validator.validate(form).isEmpty());
    }

    /** Menguji penerimaan nilai tepat pada batas minimum dan maksimum. */
    @Test
    void menerimaNilaiPadaBatasRentang() {
        PengukuranForm form = buatFormValid();
        form.setBeratBadan(new BigDecimal("2.0"));
        form.setTinggiBadan(new BigDecimal("40.0"));

        assertTrue(validator.validate(form).isEmpty());

        form.setBeratBadan(new BigDecimal("40.0"));
        form.setTinggiBadan(new BigDecimal("130.0"));

        assertTrue(validator.validate(form).isEmpty());
    }

    /** Menguji penolakan data wajib yang belum diisi. */
    @Test
    void menolakDataWajibYangKosong() {
        PengukuranForm form = new PengukuranForm();

        assertEquals(4, validator.validate(form).size());
    }

    private PengukuranForm buatFormValid() {
        PengukuranForm form = new PengukuranForm();
        form.setAnakId(1L);
        form.setTanggalUkur(LocalDate.now());
        form.setBeratBadan(new BigDecimal("10.5"));
        form.setTinggiBadan(new BigDecimal("80.0"));
        form.setCatatan("Pengukuran rutin");

        return form;
    }
}
