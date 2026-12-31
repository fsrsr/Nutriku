package com.nutriku.auth;

import com.nutriku.auth.entity.Admin;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.Role;
import com.nutriku.auth.entity.StatusPengguna;
import com.nutriku.auth.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);

    private OrangTua orangTua(String nama, StatusPengguna status) {
        return new OrangTua(nama, "Siti.Rahma@Nutriku.id ", encoder.encode("rahasia1"), "081234567801",
                status, "RW 05", "05");
    }

    @Test
    void inisialDariDuaKataPertama() {
        assertEquals("SR", orangTua("Siti Rahma", StatusPengguna.KEDUANYA).getInisial());
        assertEquals("KM", new Admin("kader margasari", "k@n.id", "x", null, "Margasari").getInisial());
        assertEquals("SN", orangTua("  Siti   Nur Aisyah ", StatusPengguna.KEDUANYA).getInisial());
        assertEquals("S", orangTua("Siti", StatusPengguna.KEDUANYA).getInisial());
        assertEquals("?", orangTua(" ", StatusPengguna.KEDUANYA).getInisial());
    }

    @Test
    void peranDanHalamanAwalLewatPolymorphism() {
        List<User> pengguna = List.of(
                orangTua("Siti Rahma", StatusPengguna.KEDUANYA),
                new Admin("Kader Margasari", "kader@nutriku.id", "x", null, "Margasari"));
        assertEquals(Role.ORANG_TUA, pengguna.get(0).getRole());
        assertEquals("/app/beranda", pengguna.get(0).getHalamanAwal());
        assertEquals(Role.ADMIN, pengguna.get(1).getRole());
        assertEquals("/admin/dashboard", pengguna.get(1).getHalamanAwal());
    }

    @Test
    void emailDisimpanHurufKecil() {
        assertEquals("siti.rahma@nutriku.id", orangTua("Siti Rahma", StatusPengguna.KEDUANYA).getEmail());
    }

    @Test
    void isMenyusuiSesuaiStatus() {
        assertTrue(orangTua("A", StatusPengguna.IBU_MENYUSUI).isMenyusui());
        assertTrue(orangTua("A", StatusPengguna.KEDUANYA).isMenyusui());
        assertFalse(orangTua("A", StatusPengguna.ORANG_TUA_BALITA).isMenyusui());
    }

    @Test
    void gantiPasswordMengecekKataSandiLama() {
        OrangTua ot = orangTua("Siti Rahma", StatusPengguna.KEDUANYA);
        assertThrows(IllegalArgumentException.class, () -> ot.gantiPassword("salah", "baru123", encoder));
        assertThrows(IllegalArgumentException.class, () -> ot.gantiPassword("rahasia1", "123", encoder));
        ot.gantiPassword("rahasia1", "baru123", encoder);
        assertTrue(encoder.matches("baru123", ot.getPasswordHash()));
    }

    @Test
    void perbaruiProfilMenghitungRwDanMengosongkanBeratBukanIbuMenyusui() {
        OrangTua ot = orangTua("Siti Rahma", StatusPengguna.KEDUANYA);
        ot.perbaruiProfil(" Siti R ", "081200000000", StatusPengguna.KEDUANYA, "Jl. Merkurius, rw 7", 55.5);
        assertEquals("Siti R", ot.getNama());
        assertEquals("07", ot.getRw());
        assertEquals(55.5, ot.getBeratBadanIbu());

        ot.perbaruiProfil("Siti R", "081200000000", StatusPengguna.ORANG_TUA_BALITA, "Margasari", 55.5);
        assertEquals(null, ot.getRw());
        assertEquals(null, ot.getBeratBadanIbu());
    }

    @Test
    void rwDiambilDariAlamat() {
        assertEquals("05", OrangTua.rwDariAlamat("Jl. Saturnus, RW 05 Margasari"));
        assertEquals("12", OrangTua.rwDariAlamat("rw.12"));
        assertEquals(null, OrangTua.rwDariAlamat("Margasari"));
        assertEquals(null, OrangTua.rwDariAlamat(null));
    }

    @Test
    void roleDariTeksFormLogin() {
        assertEquals(Role.ADMIN, Role.dariTeks("admin"));
        assertEquals(Role.ORANG_TUA, Role.dariTeks("ORANG_TUA"));
        assertEquals(null, Role.dariTeks("tamu"));
        assertEquals("ROLE_ADMIN", Role.ADMIN.getAuthority());
    }
}
