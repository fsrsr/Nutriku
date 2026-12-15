package com.nutriku.edukasi.entity;

import com.nutriku.common.entity.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Modul edukasi: berisi beberapa materi (video/teks) dan ditutup dengan satu quiz.
 * Komposisi: materi dan quiz ikut terhapus jika modul dihapus. Quiz dibuat bersamaan
 * dengan modul di konstruktor, sehingga setiap modul pasti punya tepat satu quiz.
 */
@Entity
@Table(name = "modul")
public class Modul extends BaseEntity {

    /** Durasi baca maksimal yang masuk akal untuk satu modul (menit). */
    public static final int DURASI_MAKS_MENIT = 120;

    /** Judul materi teks yang dibuat dari form admin. */
    public static final String JUDUL_POIN = "Poin Penting";

    @Column(nullable = false, length = 150)
    private String judul;

    @Column(nullable = false, length = 50)
    private String kategori;

    @Column(nullable = false, length = 300)
    private String ringkasan;

    @Column(name = "gambar_path", length = 255)
    private String gambarPath;

    @Column(name = "durasi_menit", nullable = false)
    private int durasiMenit;

    @OneToMany(mappedBy = "modul", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("urutan ASC")
    private List<Materi> materiList = new ArrayList<>();

    @OneToOne(mappedBy = "modul", cascade = CascadeType.ALL, orphanRemoval = true)
    private Quiz quiz;

    /** Konstruktor kosong untuk JPA. */
    protected Modul() {
    }

    /**
     * Membuat modul baru beserta quiz kosongnya.
     *
     * @param judul       judul modul
     * @param kategori    kategori, contoh "Stunting" atau "MPASI"
     * @param ringkasan   ringkasan singkat untuk kartu daftar modul
     * @param durasiMenit perkiraan lama baca dalam menit
     */
    public Modul(String judul, String kategori, String ringkasan, int durasiMenit) {
        setJudul(judul);
        setKategori(kategori);
        setRingkasan(ringkasan);
        setDurasiMenit(durasiMenit);
        this.quiz = new Quiz(this);
    }

    /**
     * Menambahkan materi ke modul. Daftar materi selalu diurutkan lagi berdasarkan nomor urutan.
     *
     * @param materi materi baru
     * @throws IllegalArgumentException jika nomor urutan sudah dipakai materi lain
     */
    public void tambahMateri(Materi materi) {
        for (Materi ada : materiList) {
            if (ada.getUrutan() == materi.getUrutan()) {
                throw new IllegalArgumentException("Urutan " + materi.getUrutan() + " sudah dipakai materi lain.");
            }
        }
        materi.setModul(this);
        materiList.add(materi);
        Collections.sort(materiList);
    }

    /**
     * Mengganti seluruh materi dengan isi dari form admin: video (jika link diisi) lalu poin penting.
     *
     * @param urlYoutube link YouTube, boleh kosong
     * @param poin       poin penting, satu poin per baris
     */
    public void perbaruiMateri(String urlYoutube, String poin) {
        materiList.clear();
        int urutan = 1;
        if (urlYoutube != null && !urlYoutube.isBlank()) {
            tambahMateri(new MateriVideo("Video " + judul, urutan++, urlYoutube));
        }
        tambahMateri(new MateriTeks(JUDUL_POIN, urutan, poin));
    }

    /** @return jumlah materi di modul ini */
    public int getJumlahMateri() {
        return materiList.size();
    }

    /** @return materi video pertama, kosong jika modul tidak punya video */
    public Optional<MateriVideo> getVideo() {
        return materiList.stream()
                .filter(MateriVideo.class::isInstance)
                .map(MateriVideo.class::cast)
                .findFirst();
    }

    /** @return materi teks pertama, kosong jika modul tidak punya teks */
    public Optional<MateriTeks> getTeks() {
        return materiList.stream()
                .filter(MateriTeks.class::isInstance)
                .map(MateriTeks.class::cast)
                .findFirst();
    }

    /**
     * Dipakai pencarian topik: kata kunci dicari di judul dan kategori, tidak membedakan huruf besar/kecil.
     *
     * @param kataKunci kata kunci, kosong berarti semua cocok
     * @return true jika modul cocok dengan kata kunci
     */
    public boolean cocokDengan(String kataKunci) {
        if (kataKunci == null || kataKunci.isBlank()) {
            return true;
        }
        String kunci = kataKunci.strip().toLowerCase(Locale.ROOT);
        return judul.toLowerCase(Locale.ROOT).contains(kunci)
                || kategori.toLowerCase(Locale.ROOT).contains(kunci);
    }

    /** @return judul modul */
    public String getJudul() {
        return judul;
    }

    /**
     * @param judul judul modul, tidak boleh kosong
     * @throws IllegalArgumentException jika kosong
     */
    public void setJudul(String judul) {
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul modul wajib diisi.");
        }
        this.judul = judul.strip();
    }

    /** @return kategori modul */
    public String getKategori() {
        return kategori;
    }

    /**
     * @param kategori kategori modul, tidak boleh kosong
     * @throws IllegalArgumentException jika kosong
     */
    public void setKategori(String kategori) {
        if (kategori == null || kategori.isBlank()) {
            throw new IllegalArgumentException("Kategori modul wajib diisi.");
        }
        this.kategori = kategori.strip();
    }

    /** @return ringkasan modul */
    public String getRingkasan() {
        return ringkasan;
    }

    /**
     * @param ringkasan ringkasan modul, tidak boleh kosong
     * @throws IllegalArgumentException jika kosong
     */
    public void setRingkasan(String ringkasan) {
        if (ringkasan == null || ringkasan.isBlank()) {
            throw new IllegalArgumentException("Ringkasan modul wajib diisi.");
        }
        this.ringkasan = ringkasan.strip();
    }

    /** @return path gambar relatif terhadap folder upload, null jika tanpa gambar */
    public String getGambarPath() {
        return gambarPath;
    }

    /** @param gambarPath path gambar dari {@code FileStorageService} */
    public void setGambarPath(String gambarPath) {
        this.gambarPath = gambarPath;
    }

    /** @return perkiraan lama baca (menit) */
    public int getDurasiMenit() {
        return durasiMenit;
    }

    /**
     * @param durasiMenit lama baca, 1 sampai {@value #DURASI_MAKS_MENIT} menit
     * @throws IllegalArgumentException jika di luar rentang
     */
    public void setDurasiMenit(int durasiMenit) {
        if (durasiMenit < 1 || durasiMenit > DURASI_MAKS_MENIT) {
            throw new IllegalArgumentException("Durasi modul 1 sampai " + DURASI_MAKS_MENIT + " menit.");
        }
        this.durasiMenit = durasiMenit;
    }

    /** @return daftar materi urut nomor urutan (tidak bisa diubah langsung) */
    public List<Materi> getMateriList() {
        return Collections.unmodifiableList(materiList);
    }

    /** @return quiz penutup modul */
    public Quiz getQuiz() {
        return quiz;
    }
}
