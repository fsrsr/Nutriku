package com.nutriku.forum.service;

import com.nutriku.auth.entity.User;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.forum.entity.KategoriForum;
import com.nutriku.forum.entity.Komentar;
import com.nutriku.forum.entity.Postingan;
import com.nutriku.forum.repository.PostinganRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Data awal forum untuk profil dev: 3 diskusi beserta komentarnya sesuai prototype.
 * Dijalankan setelah aplikasi siap (setelah {@code DataSeeder} membuat akun), hanya jika belum ada postingan.
 */
@Component
@Profile("dev")
@ConditionalOnProperty(name = "nutriku.seed", havingValue = "true")
public class SeederForum {

    private static final Logger LOG = LoggerFactory.getLogger(SeederForum.class);

    private final PostinganRepository postinganRepository;
    private final UserRepository userRepository;

    /**
     * @param postinganRepository repository postingan
     * @param userRepository      repository pengguna
     */
    public SeederForum(PostinganRepository postinganRepository, UserRepository userRepository) {
        this.postinganRepository = postinganRepository;
        this.userRepository = userRepository;
    }

    /**
     * Mengisi diskusi contoh jika forum masih kosong dan akun demo tersedia.
     */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void isi() {
        if (postinganRepository.count() > 0) {
            return;
        }
        Optional<User> siti = akun("siti.rahma");
        Optional<User> rina = akun("ibu.rina");
        Optional<User> dewi = akun("ibu.dewi");
        Optional<User> lilis = akun("ibu.lilis");
        Optional<User> maya = akun("ibu.maya");
        if (siti.isEmpty() || rina.isEmpty() || dewi.isEmpty() || lilis.isEmpty() || maya.isEmpty()) {
            LOG.info("SeederForum: akun demo tidak lengkap, diskusi contoh tidak dibuat.");
            return;
        }

        // Yang terlama disimpan lebih dulu agar urutan tab Semua sama dengan prototype
        Postingan resep = new Postingan(siti.get(), "Resep Telur Kukus Lembut Favorit Aisyah", KategoriForum.RESEP,
                "Kocok 1 telur, 3 sdm kaldu ayam, sedikit wortel parut, lalu kukus 12 menit dengan api kecil. "
                        + "Lembut banget dan cepat habis!");
        simpan(resep, rina.get(), lilis.get(), maya.get());

        Postingan pertumbuhan = new Postingan(maya.get(), "Alhamdulillah Z-score anak naik dari Waspada ke Normal",
                KategoriForum.PERTUMBUHAN,
                "Mau berbagi semangat, setelah 3 bulan konsisten tambah telur 1 butir sehari dan rutin timbang "
                        + "di Posyandu RW 05, tinggi badan anak membaik.");
        pertumbuhan.tambahKomentar(new Komentar(lilis.get(), "Wah hebat Bun! Terima kasih inspirasinya."));
        simpan(pertumbuhan, siti.get(), rina.get(), dewi.get(), lilis.get());

        Postingan mpasi = new Postingan(rina.get(),
                "Tips mengolah ikan kembung agar tidak amis untuk MPASI 1 tahun?", KategoriForum.MPASI,
                "Halo bunda, anak saya sering menolak kalau dikasih ikan karena bau amis. "
                        + "Ada tips bumbu aromatik yang aman untuk balita?");
        mpasi.tambahKomentar(new Komentar(siti.get(),
                "Bisa lumuri jeruk nipis 10 menit lalu bilas, dan masak dengan jahe serta daun salam ya Bun."));
        mpasi.tambahKomentar(new Komentar(dewi.get(),
                "Coba dibuat pepes ikan kembung atau dicampur tahu kukus, biasanya anak lebih suka teksturnya."));
        simpan(mpasi, dewi.get(), lilis.get());

        LOG.info("SeederForum: 3 diskusi contoh dibuat.");
    }

    private void simpan(Postingan postingan, User... penyuka) {
        for (User pengguna : penyuka) {
            postingan.sukaiOleh(pengguna);
        }
        postinganRepository.save(postingan);
    }

    private Optional<User> akun(String nama) {
        return userRepository.findByEmail(nama + "@nutriku.id");
    }
}
