package com.nutriku.forum.dto;

import java.util.List;

/**
 * Data halaman detail diskusi.
 *
 * @param postingan    postingan yang dibuka
 * @param komentarList komentar, terlama di depan
 */
public record DetailPostingan(KartuPostingan postingan, List<KartuKomentar> komentarList) {
}
