package com.nutriku.edukasi.service;

import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.edukasi.entity.HasilQuiz;
import com.nutriku.edukasi.entity.JawabanTidakValidException;
import com.nutriku.edukasi.entity.Modul;
import com.nutriku.edukasi.entity.ProgresBelajar;
import com.nutriku.edukasi.entity.Soal;
import com.nutriku.edukasi.repository.HasilQuizRepository;
import com.nutriku.edukasi.repository.ModulRepository;
import com.nutriku.edukasi.repository.ProgresBelajarRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data awal fitur edukasi untuk profil dev: 6 modul beserta poin dan soal sesuai prototype.
 * Modul "Mengenal Stunting" ditandai selesai untuk Siti Rahma.
 * Dijalankan setelah aplikasi siap (setelah {@code DataSeeder} membuat akun), hanya jika tabel modul kosong.
 */
@Component
@Profile("dev")
@ConditionalOnProperty(name = "nutriku.seed", havingValue = "true")
public class SeederEdukasi {

    private static final Logger LOG = LoggerFactory.getLogger(SeederEdukasi.class);
    private static final String EMAIL_SITI = "siti.rahma@nutriku.id";

    private final ModulRepository modulRepository;
    private final HasilQuizRepository hasilQuizRepository;
    private final ProgresBelajarRepository progresRepository;
    private final UserRepository userRepository;
    private final Clock clock;

    /**
     * @param modulRepository     repository modul
     * @param hasilQuizRepository repository hasil quiz
     * @param progresRepository   repository progres belajar
     * @param userRepository      repository pengguna
     * @param clock               jam aplikasi
     */
    public SeederEdukasi(ModulRepository modulRepository, HasilQuizRepository hasilQuizRepository,
                         ProgresBelajarRepository progresRepository, UserRepository userRepository, Clock clock) {
        this.modulRepository = modulRepository;
        this.hasilQuizRepository = hasilQuizRepository;
        this.progresRepository = progresRepository;
        this.userRepository = userRepository;
        this.clock = clock;
    }

    /**
     * Mengisi modul contoh jika tabel modul masih kosong.
     */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void isi() {
        if (modulRepository.count() > 0) {
            return;
        }
        Modul stunting = buat("Mengenal Stunting", "Stunting", 4,
                "Pahami penyebab, dampak jangka panjang, dan cara pencegahan stunting pada 1000 HPK.",
                """
                Stunting adalah gangguan pertumbuhan akibat kurang gizi kronis.
                Ditandai tinggi badan menurut umur di bawah -2 SD standar WHO.
                Pencegahan paling efektif dilakukan sejak kehamilan hingga usia 2 tahun.""",
                new Soal("Apa batas standar WHO untuk kategori stunting (TB/U)?",
                        "Di bawah -2 SD", "Di atas 0 SD", "Antara 0 sampai +1 SD", 'A',
                        "Menurut WHO, anak dikategorikan stunting jika Z-score TB/U berada di bawah -2 SD."),
                new Soal("Periode emas pencegahan stunting disebut...",
                        "500 HPK", "1000 HPK", "2000 HPK", 'B',
                        "1000 Hari Pertama Kehidupan (sejak hamil hingga anak usia 2 tahun) adalah periode paling kritis."));
        buat("Pentingnya ASI Eksklusif", "ASI", 3,
                "Manfaat ASI selama 6 bulan pertama untuk daya tahan tubuh dan pertumbuhan bayi.",
                """
                ASI memenuhi 100% kebutuhan gizi bayi usia 0 sampai 6 bulan.
                Kolostrum mengandung antibodi alami penangkal infeksi.
                Ibu menyusui membutuhkan tambahan kalori dan cairan harian.""",
                new Soal("Berapa lama rekomendasi pemberian ASI eksklusif?",
                        "3 bulan", "6 bulan", "12 bulan", 'B',
                        "ASI eksklusif diberikan penuh selama 6 bulan pertama tanpa makanan/minuman lain."));
        buat("MPASI yang Bergizi", "MPASI", 5,
                "Panduan tekstur, porsi, dan komposisi MPASI mulai usia 6 bulan.",
                """
                Mulai MPASI tepat saat bayi berusia 6 bulan.
                Pastikan mengandung karbohidrat, protein hewani, lemak tambahan, dan sayur.
                Tingkatkan tekstur bertahap dari lumat ke makanan keluarga.""",
                new Soal("Kapan waktu ideal memulai MPASI?",
                        "Usia 4 bulan", "Usia 6 bulan", "Usia 9 bulan", 'B',
                        "MPASI dimulai tepat di usia 6 bulan saat ASI saja tidak lagi mencukupi kebutuhan gizi."));
        buat("Protein untuk Pertumbuhan Anak", "Nutrisi", 4,
                "Mengapa protein hewani sangat penting untuk mencegah gagal tumbuh.",
                """
                Protein hewani memiliki asam amino esensial lengkap.
                Sumber terjangkau: telur, ikan kembung, hati ayam, dan daging.
                Sertakan protein hewani di setiap kali waktu makan anak.""",
                new Soal("Contoh sumber protein hewani yang baik dan terjangkau adalah...",
                        "Telur & ikan kembung", "Kerupuk", "Air tajin", 'A',
                        "Telur dan ikan kembung kaya protein serta omega-3 yang sangat baik untuk pertumbuhan."));
        buat("Pola Makan Seimbang", "Nutrisi", 4,
                "Menerapkan prinsip Isi Piringku untuk balita dan ibu menyusui.",
                """
                Variasikan bahan pangan lokal setiap hari.
                Batasi gula, garam, dan makanan ultra-proses.
                Cukupi kebutuhan air putih dan buah segar.""",
                new Soal("Prinsip makan seimbang Kemenkes dikenal dengan istilah...",
                        "Isi Piringku", "Makan Cepat", "Diet Ketat", 'A',
                        "Isi Piringku membagi porsi makanan pokok, lauk pauk, sayur, dan buah secara seimbang."));
        buat("Pemantauan Pertumbuhan Anak", "Pertumbuhan", 3,
                "Pentingnya menimbang dan mengukur tinggi badan rutin setiap bulan.",
                """
                Lakukan pengukuran minimal sebulan sekali di Posyandu.
                Perhatikan tren grafik, bukan hanya satu kali angka.
                Segera konsultasi jika status masuk kategori Waspada atau Berisiko.""",
                new Soal("Seberapa sering idealnya anak balita ditimbang dan diukur?",
                        "Setahun sekali", "Setiap bulan", "Saat sakit saja", 'B',
                        "Pemantauan rutin setiap bulan membantu mendeteksi gangguan pertumbuhan lebih awal."));
        tandaiSelesaiUntukSiti(stunting);
        LOG.info("SeederEdukasi: 6 modul edukasi beserta soal quiz dibuat.");
    }

    private Modul buat(String judul, String kategori, int durasi, String ringkasan, String poin, Soal... soal) {
        Modul modul = new Modul(judul, kategori, ringkasan, durasi);
        modul.perbaruiMateri(null, poin);
        for (Soal s : soal) {
            modul.getQuiz().tambahSoal(s);
        }
        return modulRepository.save(modul);
    }

    /** Siti mengerjakan quiz "Mengenal Stunting" dengan semua jawaban benar. */
    private void tandaiSelesaiUntukSiti(Modul modul) {
        userRepository.findByEmail(EMAIL_SITI)
                .filter(OrangTua.class::isInstance)
                .map(OrangTua.class::cast)
                .ifPresent(siti -> {
                    modulRepository.flush();
                    Map<Long, Character> jawaban = new HashMap<>();
                    List<Soal> daftarSoal = modul.getQuiz().getSoalList();
                    daftarSoal.forEach(s -> jawaban.put(s.getId(), s.getKunci()));
                    try {
                        HasilQuiz hasil = modul.getQuiz().periksa(jawaban, siti, LocalDateTime.now(clock));
                        hasilQuizRepository.save(hasil);
                    } catch (JawabanTidakValidException e) {
                        LOG.warn("SeederEdukasi: hasil quiz contoh gagal dibuat: {}", e.getMessage());
                    }
                    ProgresBelajar progres = new ProgresBelajar(siti, modul);
                    progres.tandaiSelesai(LocalDate.now(clock));
                    progresRepository.save(progres);
                });
    }
}
