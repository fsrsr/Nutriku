package com.nutriku.forum.service;

import com.nutriku.auth.entity.Role;
import com.nutriku.auth.entity.User;
import com.nutriku.auth.service.PenggunaService;
import com.nutriku.common.exception.AksesDitolakException;
import com.nutriku.common.exception.DataTidakDitemukanException;
import com.nutriku.forum.dto.DetailPostingan;
import com.nutriku.forum.dto.KartuKomentar;
import com.nutriku.forum.dto.KartuPostingan;
import com.nutriku.forum.dto.KomentarForm;
import com.nutriku.forum.dto.PostinganForm;
import com.nutriku.forum.entity.KategoriForum;
import com.nutriku.forum.entity.Komentar;
import com.nutriku.forum.entity.KontenForum;
import com.nutriku.forum.entity.Postingan;
import com.nutriku.forum.repository.KomentarRepository;
import com.nutriku.forum.repository.PostinganRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Logika forum diskusi (F-11). Orang tua menulis, berkomentar, dan menyukai; admin membaca dan memoderasi.
 */
@Service
@Transactional
public class ForumService {

    private final PostinganRepository postinganRepository;
    private final KomentarRepository komentarRepository;
    private final PenggunaService penggunaService;
    private final Clock clock;

    /**
     * @param postinganRepository repository postingan
     * @param komentarRepository  repository komentar
     * @param penggunaService     layanan pengguna
     * @param clock               jam aplikasi
     */
    public ForumService(PostinganRepository postinganRepository, KomentarRepository komentarRepository,
                        PenggunaService penggunaService, Clock clock) {
        this.postinganRepository = postinganRepository;
        this.komentarRepository = komentarRepository;
        this.penggunaService = penggunaService;
        this.clock = clock;
    }

    /**
     * Daftar diskusi. Tab Semua urut terbaru, tab Populer urut jumlah suka (jika sama, terbaru di depan).
     *
     * @param kategori filter kategori, null berarti semua
     * @param cari     potongan judul, boleh null
     * @param populer  true untuk tab Populer
     * @param email    email pengguna yang login
     * @return kartu diskusi
     */
    @Transactional(readOnly = true)
    public List<KartuPostingan> daftar(KategoriForum kategori, String cari, boolean populer, String email) {
        User pembaca = penggunaService.cariDenganEmail(email);
        String judul = cari == null ? "" : cari.strip();
        List<Postingan> hasil = kategori == null
                ? postinganRepository.findByJudulContainingIgnoreCaseOrderByIdDesc(judul)
                : postinganRepository.findByKategoriAndJudulContainingIgnoreCaseOrderByIdDesc(kategori, judul);
        if (populer) {
            hasil = hasil.stream()
                    .sorted(Comparator.comparingInt(Postingan::getJumlahSuka).reversed())
                    .toList();
        }
        LocalDateTime sekarang = LocalDateTime.now(clock);
        return hasil.stream().map(p -> KartuPostingan.dari(p, pembaca, sekarang)).toList();
    }

    /**
     * @param id    id postingan
     * @param email email pengguna yang login
     * @return postingan beserta komentarnya
     * @throws DataTidakDitemukanException jika postingan tidak ada
     */
    @Transactional(readOnly = true)
    public DetailPostingan detail(Long id, String email) {
        User pembaca = penggunaService.cariDenganEmail(email);
        LocalDateTime sekarang = LocalDateTime.now(clock);
        KartuPostingan kartu = KartuPostingan.dari(cariPostingan(id), pembaca, sekarang);
        List<KartuKomentar> komentar = komentarRepository.findByPostinganIdOrderByIdAsc(id).stream()
                .map(k -> KartuKomentar.dari(k, pembaca, sekarang))
                .toList();
        return new DetailPostingan(kartu, komentar);
    }

    /**
     * @param form  data diskusi baru
     * @param email email orang tua yang login
     * @return id postingan yang tersimpan
     */
    public Long buat(PostinganForm form, String email) {
        Postingan postingan = new Postingan(cariOrangTua(email), form.getJudul().strip(), form.getKategori(),
                form.getIsi().strip());
        return postinganRepository.save(postingan).getId();
    }

    /**
     * @param postinganId id postingan yang dikomentari
     * @param form        data komentar
     * @param email       email orang tua yang login
     */
    public void komentari(Long postinganId, KomentarForm form, String email) {
        cariPostingan(postinganId).tambahKomentar(new Komentar(cariOrangTua(email), form.getIsi().strip()));
    }

    /**
     * Suka atau batal suka pada postingan.
     *
     * @param id    id postingan
     * @param email email orang tua yang login
     */
    public void sukaiPostingan(Long id, String email) {
        cariPostingan(id).sukaiOleh(cariOrangTua(email));
    }

    /**
     * Suka atau batal suka pada komentar.
     *
     * @param id    id komentar
     * @param email email orang tua yang login
     * @return id postingan induknya
     */
    public Long sukaiKomentar(Long id, String email) {
        Komentar komentar = cariKomentar(id);
        komentar.sukaiOleh(cariOrangTua(email));
        return komentar.getPostingan().getId();
    }

    /**
     * Menghapus postingan beserta komentar dan sukanya.
     *
     * @param id    id postingan
     * @param email email pengguna yang login
     * @throws AksesDitolakException jika bukan penulis atau admin
     */
    public void hapusPostingan(Long id, String email) {
        Postingan postingan = cariPostingan(id);
        pastikanBolehHapus(postingan, email);
        postinganRepository.delete(postingan);
    }

    /**
     * Menghapus komentar.
     *
     * @param id    id komentar
     * @param email email pengguna yang login
     * @return id postingan induknya
     * @throws AksesDitolakException jika bukan penulis atau admin
     */
    public Long hapusKomentar(Long id, String email) {
        Komentar komentar = cariKomentar(id);
        pastikanBolehHapus(komentar, email);
        Postingan postingan = komentar.getPostingan();
        postingan.hapusKomentar(komentar);
        return postingan.getId();
    }

    private void pastikanBolehHapus(KontenForum konten, String email) {
        if (!konten.bolehDihapusOleh(penggunaService.cariDenganEmail(email))) {
            throw new AksesDitolakException("Anda hanya bisa menghapus tulisan sendiri.");
        }
    }

    private Postingan cariPostingan(Long id) {
        return postinganRepository.findById(id)
                .orElseThrow(() -> new DataTidakDitemukanException("Diskusi", id));
    }

    private Komentar cariKomentar(Long id) {
        return komentarRepository.findById(id)
                .orElseThrow(() -> new DataTidakDitemukanException("Komentar", id));
    }

    /**
     * Hanya orang tua yang boleh menulis dan menyukai, admin bertugas moderasi. Peran dicek lewat getRole(),
     * bukan instanceof, karena pengguna bisa berupa proxy Hibernate saat ia membuka tulisannya sendiri.
     */
    private User cariOrangTua(String email) {
        User pengguna = penggunaService.cariDenganEmail(email);
        if (pengguna.getRole() != Role.ORANG_TUA) {
            throw new AksesDitolakException("Hanya orang tua yang bisa menulis dan menyukai di forum.");
        }
        return pengguna;
    }
}
