package com.nutriku.edukasi.service;

import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.common.exception.AksesDitolakException;
import com.nutriku.common.exception.DataTidakDitemukanException;
import com.nutriku.common.service.FileStorageService;
import com.nutriku.edukasi.dto.DaftarModul;
import com.nutriku.edukasi.dto.KartuModul;
import com.nutriku.edukasi.dto.ModulForm;
import com.nutriku.edukasi.dto.QuizSesi;
import com.nutriku.edukasi.dto.SoalForm;
import com.nutriku.edukasi.entity.HasilQuiz;
import com.nutriku.edukasi.entity.JawabanTidakValidException;
import com.nutriku.edukasi.entity.Modul;
import com.nutriku.edukasi.entity.ProgresBelajar;
import com.nutriku.edukasi.entity.Quiz;
import com.nutriku.edukasi.entity.Soal;
import com.nutriku.edukasi.repository.HasilQuizRepository;
import com.nutriku.edukasi.repository.ModulRepository;
import com.nutriku.edukasi.repository.ProgresBelajarRepository;
import com.nutriku.edukasi.repository.SoalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Logika fitur Edukasi dan Quiz (F-10) serta kelola modul dan soal oleh admin (F-14).
 * Karena open-in-view dimatikan, koleksi yang dibutuhkan halaman dimuat di sini sebelum transaksi selesai.
 */
@Service
@Transactional
public class EdukasiService {

    /** Sub-folder upload untuk gambar modul. */
    public static final String FOLDER_GAMBAR = "modul";

    private final ModulRepository modulRepository;
    private final SoalRepository soalRepository;
    private final HasilQuizRepository hasilQuizRepository;
    private final ProgresBelajarRepository progresRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final Clock clock;

    /**
     * @param modulRepository     repository modul
     * @param soalRepository      repository soal
     * @param hasilQuizRepository repository hasil quiz
     * @param progresRepository   repository progres belajar
     * @param userRepository      repository pengguna
     * @param fileStorageService  penyimpan gambar modul
     * @param clock               jam aplikasi
     */
    public EdukasiService(ModulRepository modulRepository, SoalRepository soalRepository,
                          HasilQuizRepository hasilQuizRepository, ProgresBelajarRepository progresRepository,
                          UserRepository userRepository, FileStorageService fileStorageService, Clock clock) {
        this.modulRepository = modulRepository;
        this.soalRepository = soalRepository;
        this.hasilQuizRepository = hasilQuizRepository;
        this.progresRepository = progresRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.clock = clock;
    }

    // ==================== Orang tua ====================

    /**
     * Daftar modul untuk halaman Edukasi, lengkap dengan status selesai per pengguna.
     *
     * @param email        email orang tua yang login
     * @param hanyaSelesai true untuk tab "Topik Selesai"
     * @param kataKunci    kata kunci pencarian judul/kategori, boleh kosong
     * @return kartu modul dan ringkasan progres
     */
    @Transactional(readOnly = true)
    public DaftarModul daftarModul(String email, boolean hanyaSelesai, String kataKunci) {
        Set<Long> idSelesai = new HashSet<>(progresRepository.idModulSelesai(email));
        List<Modul> semua = modulRepository.findAllByOrderByIdAsc();
        List<KartuModul> kartu = semua.stream()
                .map(m -> new KartuModul(m, idSelesai.contains(m.getId())))
                .filter(k -> !hanyaSelesai || k.selesai())
                .filter(k -> k.modul().cocokDengan(kataKunci))
                .toList();
        int jumlahSelesai = (int) semua.stream().filter(m -> idSelesai.contains(m.getId())).count();
        return new DaftarModul(kartu, jumlahSelesai, semua.size());
    }

    /**
     * @param id id modul
     * @return modul beserta materi dan soal quiz yang sudah dimuat
     * @throws DataTidakDitemukanException jika modul tidak ada
     */
    @Transactional(readOnly = true)
    public Modul cariModul(Long id) {
        return muat(modulRepository.findById(id)
                .orElseThrow(() -> new DataTidakDitemukanException("Modul", id)));
    }

    /**
     * @param email email orang tua
     * @param modul modul yang diperiksa
     * @return true jika orang tua sudah menyelesaikan modul tersebut
     */
    @Transactional(readOnly = true)
    public boolean isSelesai(String email, Modul modul) {
        return progresRepository.idModulSelesai(email).contains(modul.getId());
    }

    /**
     * Memulai quiz sebuah modul. Status quiz disimpan pemanggil di session.
     *
     * @param modulId id modul
     * @return status quiz baru di soal pertama
     * @throws IllegalArgumentException jika quiz belum punya soal
     */
    @Transactional(readOnly = true)
    public QuizSesi mulaiQuiz(Long modulId) {
        Modul modul = cariModul(modulId);
        List<Long> idSoal = modul.getQuiz().getSoalList().stream().map(Soal::getId).toList();
        return new QuizSesi(modul.getId(), modul.getJudul(), idSoal);
    }

    /**
     * @param id id soal
     * @return soal
     * @throws DataTidakDitemukanException jika soal sudah tidak ada (misalnya dihapus admin)
     */
    @Transactional(readOnly = true)
    public Soal cariSoal(Long id) {
        return soalRepository.findById(id).orElseThrow(() -> new DataTidakDitemukanException("Soal", id));
    }

    /**
     * Mencatat jawaban untuk soal yang sedang tampil ("Periksa Jawaban").
     *
     * @param sesi  status quiz di session
     * @param huruf huruf jawaban
     * @return true jika jawaban benar
     * @throws IllegalArgumentException jika huruf tidak ada di pilihan soal
     */
    @Transactional(readOnly = true)
    public boolean jawabSoal(QuizSesi sesi, char huruf) {
        Soal soal = cariSoal(sesi.getIdSoalSekarang());
        int indeks = Soal.HURUF_PILIHAN.indexOf(Character.toUpperCase(huruf));
        if (indeks < 0 || indeks >= soal.getPilihan().size()) {
            throw new IllegalArgumentException("Pilihan jawaban tidak valid.");
        }
        sesi.catatJawaban(huruf);
        return soal.isBenar(huruf);
    }

    /**
     * Menilai quiz lewat {@link Quiz#periksa}, menyimpan hasilnya, dan menandai modul selesai.
     *
     * @param sesi  status quiz yang sudah sampai soal terakhir
     * @param email email orang tua yang login
     * @return hasil quiz yang tersimpan
     * @throws JawabanTidakValidException jika quiz tidak bisa dinilai
     */
    public HasilQuiz selesaikanQuiz(QuizSesi sesi, String email) throws JawabanTidakValidException {
        OrangTua orangTua = cariOrangTua(email);
        Modul modul = modulRepository.findById(sesi.getModulId())
                .orElseThrow(() -> new DataTidakDitemukanException("Modul", sesi.getModulId()));
        HasilQuiz hasil = modul.getQuiz().periksa(sesi.getJawaban(), orangTua, LocalDateTime.now(clock));
        hasilQuizRepository.save(hasil);

        ProgresBelajar progres = progresRepository.findByPenggunaIdAndModulId(orangTua.getId(), modul.getId())
                .orElseGet(() -> new ProgresBelajar(orangTua, modul));
        progres.tandaiSelesai(LocalDate.now(clock));
        progresRepository.save(progres);
        return hasil;
    }

    /**
     * @param id    id hasil quiz
     * @param email email orang tua yang login
     * @return hasil quiz milik orang tua tersebut (judul modul sudah dimuat)
     * @throws DataTidakDitemukanException jika tidak ada
     * @throws AksesDitolakException       jika milik orang tua lain
     */
    @Transactional(readOnly = true)
    public HasilQuiz cariHasilMilik(Long id, String email) {
        HasilQuiz hasil = hasilQuizRepository.findById(id)
                .orElseThrow(() -> new DataTidakDitemukanException("Hasil quiz", id));
        if (!hasil.getPengguna().getEmail().equals(email)) {
            throw new AksesDitolakException("Hasil quiz ini bukan milik Anda.");
        }
        hasil.getQuiz().getModul().getJudul();
        return hasil;
    }

    // ==================== Admin: modul ====================

    /**
     * @return semua modul untuk tabel admin, materi dan soal sudah dimuat
     */
    @Transactional(readOnly = true)
    public List<Modul> semuaModul() {
        List<Modul> semua = modulRepository.findAllByOrderByIdAsc();
        semua.forEach(this::muat);
        return semua;
    }

    /**
     * @param form   data modul
     * @param gambar gambar modul, boleh kosong
     * @return modul yang tersimpan
     */
    public Modul tambahModul(ModulForm form, MultipartFile gambar) {
        Modul modul = new Modul(form.getJudul(), form.getKategori(), form.getRingkasan(), form.getDurasiMenit());
        modul.perbaruiMateri(form.getUrlYoutube(), form.getPoin());
        gantiGambar(modul, gambar);
        return modulRepository.save(modul);
    }

    /**
     * @param id     id modul
     * @param form   data baru
     * @param gambar gambar baru, kosong berarti gambar lama dipertahankan
     */
    public void ubahModul(Long id, ModulForm form, MultipartFile gambar) {
        Modul modul = cariModul(id);
        modul.setJudul(form.getJudul());
        modul.setKategori(form.getKategori());
        modul.setRingkasan(form.getRingkasan());
        modul.setDurasiMenit(form.getDurasiMenit());
        modul.perbaruiMateri(form.getUrlYoutube(), form.getPoin());
        gantiGambar(modul, gambar);
    }

    /**
     * Menghapus modul beserta materi, quiz, soal, hasil quiz, progres, dan gambarnya.
     *
     * @param id id modul
     */
    public void hapusModul(Long id) {
        Modul modul = cariModul(id);
        // Dihapus lewat entity (bukan query massal) agar objek yang sudah dimuat ikut keluar dari persistence context
        hasilQuizRepository.deleteAll(hasilQuizRepository.findByQuiz(modul.getQuiz()));
        progresRepository.deleteAll(progresRepository.findByModul(modul));
        fileStorageService.hapus(modul.getGambarPath());
        modulRepository.delete(modul);
    }

    // ==================== Admin: soal ====================

    /**
     * @return semua soal beserta judul modulnya
     */
    @Transactional(readOnly = true)
    public List<Soal> semuaSoal() {
        return soalRepository.semuaDenganModul();
    }

    /**
     * @param id id soal
     * @return soal beserta quiz dan modulnya
     */
    @Transactional(readOnly = true)
    public Soal cariSoalLengkap(Long id) {
        Soal soal = cariSoal(id);
        soal.getQuiz().getModul().getJudul();
        return soal;
    }

    /**
     * @param form data soal
     */
    public void tambahSoal(SoalForm form) {
        Modul modul = cariModul(form.getModulId());
        modul.getQuiz().tambahSoal(soalDari(form));
    }

    /**
     * Mengubah soal. Jika modulnya diganti, soal dipindah ke quiz modul yang baru.
     *
     * @param id   id soal
     * @param form data baru
     */
    public void ubahSoal(Long id, SoalForm form) {
        Soal soal = cariSoal(id);
        Quiz quizLama = soal.getQuiz();
        if (quizLama.getModul().getId().equals(form.getModulId())) {
            soal.ubah(form.getPertanyaan(), form.getPilihanA(), form.getPilihanB(), form.getPilihanC(),
                    form.getPilihanD(), form.getKunciHuruf(), form.getPembahasan());
            return;
        }
        Modul modulBaru = cariModul(form.getModulId());
        quizLama.hapusSoal(soal);
        modulBaru.getQuiz().tambahSoal(soalDari(form));
    }

    /**
     * @param id id soal
     */
    public void hapusSoal(Long id) {
        Soal soal = cariSoal(id);
        soal.getQuiz().hapusSoal(soal);
    }

    // ==================== Bantuan ====================

    private Soal soalDari(SoalForm form) {
        return new Soal(form.getPertanyaan(), form.getPilihanA(), form.getPilihanB(), form.getPilihanC(),
                form.getPilihanD(), form.getKunciHuruf(), form.getPembahasan());
    }

    private void gantiGambar(Modul modul, MultipartFile gambar) {
        if (gambar == null || gambar.isEmpty()) {
            return;
        }
        String pathBaru = fileStorageService.simpan(gambar, FOLDER_GAMBAR);
        fileStorageService.hapus(modul.getGambarPath());
        modul.setGambarPath(pathBaru);
    }

    /** Memuat materi dan soal selagi transaksi masih terbuka. */
    private Modul muat(Modul modul) {
        modul.getMateriList().size();
        modul.getQuiz().getSoalList().size();
        return modul;
    }

    private OrangTua cariOrangTua(String email) {
        return userRepository.findByEmail(email)
                .filter(OrangTua.class::isInstance)
                .map(OrangTua.class::cast)
                .orElseThrow(AksesDitolakException::new);
    }
}
