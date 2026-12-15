package com.nutriku.edukasi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Materi berupa video YouTube. Video tidak disimpan di server, cukup URL-nya yang di-embed.
 */
@Entity
@DiscriminatorValue("VIDEO")
public class MateriVideo extends Materi {

    /** Awalan URL embed YouTube. */
    public static final String AWALAN_EMBED = "https://www.youtube.com/embed/";

    /** ID video YouTube selalu 11 karakter huruf, angka, garis bawah, atau tanda minus. */
    private static final Pattern POLA_ID = Pattern.compile(
            "(?:youtube\\.com/(?:watch\\?(?:.*&)?v=|embed/|shorts/)|youtu\\.be/)([A-Za-z0-9_-]{11})");

    @Column(name = "url_youtube", length = 255)
    private String urlYoutube;

    /** Konstruktor kosong untuk JPA. */
    protected MateriVideo() {
    }

    /**
     * @param judul      judul materi
     * @param urutan     nomor urutan tampil
     * @param urlYoutube link YouTube (watch?v=, youtu.be, embed, atau shorts)
     */
    public MateriVideo(String judul, int urutan, String urlYoutube) {
        super(judul, urutan);
        setUrlYoutube(urlYoutube);
    }

    /**
     * Mengambil ID video dari berbagai bentuk link YouTube.
     *
     * @param url link YouTube
     * @return ID video 11 karakter, kosong jika bukan link YouTube yang valid
     */
    public static Optional<String> ambilIdVideo(String url) {
        if (url == null || url.isBlank()) {
            return Optional.empty();
        }
        Matcher cocok = POLA_ID.matcher(url.strip());
        return cocok.find() ? Optional.of(cocok.group(1)) : Optional.empty();
    }

    /**
     * @param url link yang diperiksa
     * @return true jika link adalah link video YouTube yang dikenali
     */
    public static boolean isUrlValid(String url) {
        return ambilIdVideo(url).isPresent();
    }

    /**
     * Mengubah link watch?v=, youtu.be, atau shorts menjadi link /embed/ untuk iframe.
     *
     * @return link embed, contoh "https://www.youtube.com/embed/dQw4w9WgXcQ"
     */
    public String getEmbedUrl() {
        return AWALAN_EMBED + ambilIdVideo(urlYoutube).orElseThrow();
    }

    /** @return "Video" */
    @Override
    public String getTipe() {
        return "Video";
    }

    /** @return fragment "materiVideo" (iframe YouTube) */
    @Override
    public String tampilkan() {
        return "materiVideo";
    }

    /** @return link YouTube asli */
    public String getUrlYoutube() {
        return urlYoutube;
    }

    /**
     * @param urlYoutube link YouTube
     * @throws IllegalArgumentException jika bukan link YouTube yang valid
     */
    public void setUrlYoutube(String urlYoutube) {
        if (!isUrlValid(urlYoutube)) {
            throw new IllegalArgumentException("Link YouTube tidak valid.");
        }
        this.urlYoutube = urlYoutube.strip();
    }
}
