package com.nutriku.anak.dto;

import com.nutriku.anak.entity.Anak;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Pemeriksa {@link TanggalLahirBalita}. Aturannya ada di {@link Anak#periksaTanggalLahir}.
 */
public class TanggalLahirBalitaValidator implements ConstraintValidator<TanggalLahirBalita, LocalDate> {

    private final Clock clock;

    /**
     * @param clock jam aplikasi (zona Asia/Jakarta)
     */
    public TanggalLahirBalitaValidator(Clock clock) {
        this.clock = clock;
    }

    /**
     * @param nilai   tanggal lahir, null dianggap valid (ditangani @NotNull)
     * @param konteks konteks validasi
     * @return true jika valid
     */
    @Override
    public boolean isValid(LocalDate nilai, ConstraintValidatorContext konteks) {
        if (nilai == null) {
            return true;
        }
        Optional<String> pesan = Anak.periksaTanggalLahir(nilai, LocalDate.now(clock));
        pesan.ifPresent(p -> {
            konteks.disableDefaultConstraintViolation();
            konteks.buildConstraintViolationWithTemplate(p).addConstraintViolation();
        });
        return pesan.isEmpty();
    }
}
