package com.nutriku.anak.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validasi tanggal lahir balita: tidak di masa depan dan usia maksimal 60 bulan.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TanggalLahirBalitaValidator.class)
public @interface TanggalLahirBalita {

    /** @return pesan bawaan */
    String message() default "Tanggal lahir tidak valid.";

    /** @return grup validasi */
    Class<?>[] groups() default {};

    /** @return payload validasi */
    Class<? extends Payload>[] payload() default {};
}
