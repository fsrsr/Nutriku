package com.nutriku.anak.service;

import com.nutriku.anak.dto.AnakForm;
import com.nutriku.anak.entity.Anak;
import com.nutriku.anak.repository.AnakRepository;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.common.exception.AksesDitolakException;
import com.nutriku.common.exception.DataTidakDitemukanException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Logika data anak. Setiap operasi memeriksa bahwa anak milik orang tua yang login.
 */
@Service
@Transactional
public class AnakService {

    private final AnakRepository anakRepository;
    private final UserRepository userRepository;

    /**
     * @param anakRepository repository anak
     * @param userRepository repository pengguna
     */
    public AnakService(AnakRepository anakRepository, UserRepository userRepository) {
        this.anakRepository = anakRepository;
        this.userRepository = userRepository;
    }

    /**
     * @param email email orang tua yang login
     * @return anak milik orang tua tersebut, anak pertama di depan
     */
    @Transactional(readOnly = true)
    public List<Anak> daftarAnak(String email) {
        return anakRepository.findByOrangTuaEmailOrderByIdAsc(email);
    }

    /**
     * Mengambil anak dan memastikan pemiliknya orang tua yang login.
     *
     * @param id    id anak
     * @param email email orang tua yang login
     * @return anak milik orang tua tersebut
     * @throws DataTidakDitemukanException jika anak tidak ada
     * @throws AksesDitolakException       jika anak milik orang lain
     */
    @Transactional(readOnly = true)
    public Anak cariMilik(Long id, String email) {
        Anak anak = anakRepository.findById(id)
                .orElseThrow(() -> new DataTidakDitemukanException("Anak", id));
        if (!cariOrangTua(email).memiliki(anak)) {
            throw new AksesDitolakException("Data anak ini bukan milik Anda.");
        }
        return anak;
    }

    /**
     * @param form  data anak baru
     * @param email email orang tua yang login
     * @return anak yang tersimpan
     */
    public Anak tambah(AnakForm form, String email) {
        Anak anak = new Anak(form.getNama().strip(), form.getTanggalLahir(), form.getJenisKelamin());
        cariOrangTua(email).tambahAnak(anak);
        return anakRepository.save(anak);
    }

    /**
     * @param id    id anak
     * @param form  data baru
     * @param email email orang tua yang login
     */
    public void ubah(Long id, AnakForm form, String email) {
        Anak anak = cariMilik(id, email);
        anak.setNama(form.getNama().strip());
        anak.setTanggalLahir(form.getTanggalLahir());
        anak.setJenisKelamin(form.getJenisKelamin());
    }

    /**
     * Menghapus anak beserta seluruh pengukurannya.
     *
     * @param id    id anak
     * @param email email orang tua yang login
     */
    public void hapus(Long id, String email) {
        Anak anak = cariMilik(id, email);
        anak.getOrangTua().hapusAnak(anak);
    }

    private OrangTua cariOrangTua(String email) {
        return userRepository.findByEmail(email)
                .filter(OrangTua.class::isInstance)
                .map(OrangTua.class::cast)
                .orElseThrow(AksesDitolakException::new);
    }
}
