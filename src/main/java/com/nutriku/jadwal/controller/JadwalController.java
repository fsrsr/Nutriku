package com.nutriku.jadwal.controller;

import com.nutriku.anak.entity.Anak;
import com.nutriku.common.util.FormatUtil;
import com.nutriku.jadwal.dto.JadwalForm;
import com.nutriku.jadwal.entity.Jadwal;
import com.nutriku.jadwal.entity.JadwalImunisasi;
import com.nutriku.jadwal.entity.JadwalPosyandu;
import com.nutriku.jadwal.entity.KategoriReminder;
import com.nutriku.jadwal.entity.Pengulangan;
import com.nutriku.jadwal.entity.Reminder;
import com.nutriku.jadwal.entity.ReminderBerulang;
import com.nutriku.jadwal.service.JadwalService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Halaman Jadwal &amp; Pengingat (F-07): kalender bulanan interaktif, filter tab/anak/tanggal,
 * CRUD penuh untuk Jadwal (Posyandu &amp; Imunisasi) dan Reminder (Sekali &amp; Berulang),
 * tampilan detail, aktif/nonaktif pengingat, serta notifikasi pengingat in-app.
 */
@Controller
@RequestMapping("/app/jadwal")
public class JadwalController {

    private static final String TEMPLATE = "app/jadwal";
    private static final String MODE_EDIT_JADWAL = "JADWAL";
    private static final String MODE_EDIT_REMINDER = "REMINDER";
    private static final DateTimeFormatter FORMAT_BULAN_LABEL =
            DateTimeFormatter.ofPattern("MMMM yyyy", FormatUtil.LOCALE_ID);
    private static final List<String> NAMA_HARI = List.of("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab");

    private final JadwalService jadwalService;
    private final Clock clock;

    /**
     * @param jadwalService layanan jadwal dan pengingat
     * @param clock         jam aplikasi
     */
    public JadwalController(JadwalService jadwalService, Clock clock) {
        this.jadwalService = jadwalService;
        this.clock = clock;
    }

    /**
     * Menampilkan kalender bulanan, ringkasan KPI, notifikasi pengingat in-app,
     * daftar jadwal dan pengingat dengan filter, serta modal tambah/edit/detail bila diminta.
     *
     * @param bulan          parameter bulan format YYYY-MM, opsional
     * @param tab            tab filter: semua, jadwal, atau reminder
     * @param anakId         filter berdasarkan anak tertentu, opsional
     * @param tanggal        filter tanggal tertentu format YYYY-MM-DD, opsional
     * @param tambah         tanda buka modal tambah (1, jadwal, posyandu, imunisasi, atau reminder)
     * @param editJadwal     id jadwal untuk dibuka di modal edit, opsional
     * @param editReminder   id pengingat untuk dibuka di modal edit, opsional
     * @param detailJadwal   id jadwal untuk dibuka di modal detail, opsional
     * @param detailReminder id pengingat untuk dibuka di modal detail, opsional
     * @param auth           pengguna yang login
     * @param model          model halaman
     * @return template {@code app/jadwal}
     */
    @GetMapping
    public String halaman(@RequestParam(required = false) String bulan,
                          @RequestParam(required = false) String tab,
                          @RequestParam(required = false) Long anakId,
                          @RequestParam(required = false) String tanggal,
                          @RequestParam(required = false) String tambah,
                          @RequestParam(required = false) Long editJadwal,
                          @RequestParam(required = false) Long editReminder,
                          @RequestParam(required = false) Long detailJadwal,
                          @RequestParam(required = false) Long detailReminder,
                          Authentication auth, Model model) {
        LocalDate tanggalFilter = parseTanggal(tanggal);
        YearMonth bulanAktif = parseBulan(bulan, tanggalFilter);
        String tabAktif = normalisasiTab(tab);

        String modeEdit = null;
        Long idEdit = null;
        boolean modalTerbuka = false;

        if (editJadwal != null) {
            Jadwal target = jadwalService.cariJadwalMilik(editJadwal, auth.getName());
            model.addAttribute("jadwalForm", JadwalForm.dariJadwal(target));
            modeEdit = MODE_EDIT_JADWAL;
            idEdit = target.getId();
            modalTerbuka = true;
        } else if (editReminder != null) {
            Reminder target = jadwalService.cariReminderMilik(editReminder, auth.getName());
            model.addAttribute("jadwalForm", JadwalForm.dariReminder(target));
            modeEdit = MODE_EDIT_REMINDER;
            idEdit = target.getId();
            modalTerbuka = true;
        } else {
            Anak anakAktif = (Anak) model.getAttribute("anakAktif");
            Long anakDefault = anakId != null ? anakId : (anakAktif == null ? null : anakAktif.getId());
            LocalDate tanggalDefault = tanggalFilter != null ? tanggalFilter : LocalDate.now(clock);
            String kategoriDefault = tentukanKategoriDefault(tambah);
            model.addAttribute("jadwalForm", JadwalForm.bawaan(tanggalDefault, anakDefault, kategoriDefault));
            modalTerbuka = tambah != null;
        }

        if (detailJadwal != null) {
            isiModelDetailJadwal(model, jadwalService.cariJadwalMilik(detailJadwal, auth.getName()));
        } else if (detailReminder != null) {
            isiModelDetailReminder(model, jadwalService.cariReminderMilik(detailReminder, auth.getName()),
                    auth.getName());
        }

        return tampilkan(model, auth.getName(), bulanAktif, tabAktif, anakId, tanggalFilter,
                modalTerbuka, modeEdit, idEdit);
    }

    /**
     * Menampilkan detail satu jadwal (Posyandu atau Imunisasi) milik orang tua yang login.
     *
     * @param id    id jadwal
     * @param bulan bulan kalender aktif, opsional
     * @param tab   tab filter aktif, opsional
     * @param anakId filter anak aktif, opsional
     * @param auth  pengguna yang login
     * @param model model halaman
     * @return template {@code app/jadwal} dengan modal detail jadwal terbuka
     */
    @GetMapping("/jadwal/{id}")
    public String detailJadwal(@PathVariable Long id,
                               @RequestParam(required = false) String bulan,
                               @RequestParam(required = false) String tab,
                               @RequestParam(required = false) Long anakId,
                               Authentication auth, Model model) {
        Jadwal jadwal = jadwalService.cariJadwalMilik(id, auth.getName());
        YearMonth bulanAktif = bulan != null && !bulan.isBlank()
                ? parseBulan(bulan, null) : YearMonth.from(jadwal.getTanggal());
        Anak anakAktif = (Anak) model.getAttribute("anakAktif");
        Long anakDefault = anakId != null ? anakId : (anakAktif == null ? null : anakAktif.getId());
        model.addAttribute("jadwalForm", JadwalForm.bawaan(LocalDate.now(clock), anakDefault));
        isiModelDetailJadwal(model, jadwal);
        return tampilkan(model, auth.getName(), bulanAktif, normalisasiTab(tab), anakId, null,
                false, null, null);
    }

    /**
     * Menampilkan detail satu pengingat (sekali atau berulang) beserta waktu pengingat berikutnya
     * dan riwayat pemrosesan.
     *
     * @param id    id pengingat
     * @param bulan bulan kalender aktif, opsional
     * @param tab   tab filter aktif, opsional
     * @param anakId filter anak aktif, opsional
     * @param auth  pengguna yang login
     * @param model model halaman
     * @return template {@code app/jadwal} dengan modal detail pengingat terbuka
     */
    @GetMapping("/reminder/{id}")
    public String detailReminder(@PathVariable Long id,
                                 @RequestParam(required = false) String bulan,
                                 @RequestParam(required = false) String tab,
                                 @RequestParam(required = false) Long anakId,
                                 Authentication auth, Model model) {
        Reminder reminder = jadwalService.cariReminderMilik(id, auth.getName());
        YearMonth bulanAktif = bulan != null && !bulan.isBlank()
                ? parseBulan(bulan, null) : YearMonth.from(reminder.getTanggal());
        Anak anakAktif = (Anak) model.getAttribute("anakAktif");
        Long anakDefault = anakId != null ? anakId : (anakAktif == null ? null : anakAktif.getId());
        model.addAttribute("jadwalForm", JadwalForm.bawaan(LocalDate.now(clock), anakDefault));
        isiModelDetailReminder(model, reminder, auth.getName());
        return tampilkan(model, auth.getName(), bulanAktif, normalisasiTab(tab), anakId, null,
                false, null, null);
    }

    /**
     * Menyimpan jadwal atau pengingat baru dari form modal.
     *
     * @param jadwalForm    data form
     * @param hasil         hasil validasi Bean Validation
     * @param bulan         bulan kalender yang sedang dilihat
     * @param tab           tab filter aktif
     * @param anakIdFilter  filter anak aktif
     * @param tanggalFilter filter tanggal aktif
     * @param auth          pengguna yang login
     * @param model         model halaman
     * @param ra            flash attribute
     * @return redirect ke halaman jadwal, atau render ulang modal jika validasi gagal
     */
    @PostMapping
    public String simpan(@Valid @ModelAttribute JadwalForm jadwalForm, BindingResult hasil,
                         @RequestParam(required = false) String bulan,
                         @RequestParam(required = false) String tab,
                         @RequestParam(required = false) Long anakIdFilter,
                         @RequestParam(required = false) String tanggalFilter,
                         Authentication auth, Model model, RedirectAttributes ra) {
        LocalDate tglFilter = parseTanggal(tanggalFilter);
        YearMonth bulanAktif = parseBulan(bulan, tglFilter);
        String tabAktif = normalisasiTab(tab);

        terapkanValidasiDomain(jadwalForm, hasil);

        if (hasil.hasErrors()) {
            return tampilkan(model, auth.getName(), bulanAktif, tabAktif, anakIdFilter, tglFilter,
                    true, null, null);
        }

        try {
            jadwalService.simpan(jadwalForm, auth.getName());
        } catch (IllegalArgumentException ex) {
            hasil.rejectValue("kategori", "tidakValid", ex.getMessage());
            return tampilkan(model, auth.getName(), bulanAktif, tabAktif, anakIdFilter, tglFilter,
                    true, null, null);
        }

        YearMonth tujuan = jadwalForm.getTanggal() != null
                ? YearMonth.from(jadwalForm.getTanggal()) : bulanAktif;
        String pesan = jadwalForm.isKategoriJadwal()
                ? "Jadwal berhasil ditambahkan."
                : "Pengingat berhasil ditambahkan.";
        ra.addFlashAttribute("pesanSukses", pesan);
        return redirectKeState(tujuan, tabAktif, anakIdFilter, null);
    }

    /**
     * Memperbarui jadwal (Posyandu atau Imunisasi) milik orang tua yang login.
     *
     * @param id            id jadwal
     * @param jadwalForm    data form yang diubah
     * @param hasil         hasil validasi
     * @param bulan         bulan kalender aktif
     * @param tab           tab filter aktif
     * @param anakIdFilter  filter anak aktif
     * @param tanggalFilter filter tanggal aktif
     * @param auth          pengguna yang login
     * @param model         model halaman
     * @param ra            flash attribute
     * @return redirect ke halaman jadwal, atau render ulang modal edit jika validasi gagal
     */
    @PostMapping("/jadwal/{id}")
    public String ubahJadwal(@PathVariable Long id,
                             @Valid @ModelAttribute JadwalForm jadwalForm, BindingResult hasil,
                             @RequestParam(required = false) String bulan,
                             @RequestParam(required = false) String tab,
                             @RequestParam(required = false) Long anakIdFilter,
                             @RequestParam(required = false) String tanggalFilter,
                             Authentication auth, Model model, RedirectAttributes ra) {
        Jadwal existing = jadwalService.cariJadwalMilik(id, auth.getName());
        // Kunci kategori ke turunan jadwal yang sudah ada agar konsisten dengan struktur inheritance
        jadwalForm.setKategori(existing instanceof JadwalImunisasi
                ? JadwalForm.KATEGORI_IMUNISASI : JadwalForm.KATEGORI_POSYANDU);

        LocalDate tglFilter = parseTanggal(tanggalFilter);
        YearMonth bulanAktif = parseBulan(bulan, tglFilter);
        String tabAktif = normalisasiTab(tab);

        terapkanValidasiDomain(jadwalForm, hasil);

        if (hasil.hasErrors()) {
            return tampilkan(model, auth.getName(), bulanAktif, tabAktif, anakIdFilter, tglFilter,
                    true, MODE_EDIT_JADWAL, id);
        }

        try {
            jadwalService.ubahJadwal(id, jadwalForm, auth.getName());
        } catch (IllegalArgumentException ex) {
            hasil.rejectValue("judul", "tidakValid", ex.getMessage());
            return tampilkan(model, auth.getName(), bulanAktif, tabAktif, anakIdFilter, tglFilter,
                    true, MODE_EDIT_JADWAL, id);
        }

        YearMonth tujuan = jadwalForm.getTanggal() != null
                ? YearMonth.from(jadwalForm.getTanggal()) : bulanAktif;
        ra.addFlashAttribute("pesanSukses", "Jadwal berhasil diperbarui.");
        return redirectKeState(tujuan, tabAktif, anakIdFilter, null);
    }

    /**
     * Memperbarui pengingat (sekali atau berulang) milik orang tua yang login,
     * termasuk perubahan periode pengulangan atau peralihan Sekali dan Berulang.
     *
     * @param id            id pengingat
     * @param jadwalForm    data form yang diubah
     * @param hasil         hasil validasi
     * @param bulan         bulan kalender aktif
     * @param tab           tab filter aktif
     * @param anakIdFilter  filter anak aktif
     * @param tanggalFilter filter tanggal aktif
     * @param auth          pengguna yang login
     * @param model         model halaman
     * @param ra            flash attribute
     * @return redirect ke halaman jadwal, atau render ulang modal edit jika validasi gagal
     */
    @PostMapping("/reminder/{id}")
    public String ubahReminder(@PathVariable Long id,
                               @Valid @ModelAttribute JadwalForm jadwalForm, BindingResult hasil,
                               @RequestParam(required = false) String bulan,
                               @RequestParam(required = false) String tab,
                               @RequestParam(required = false) Long anakIdFilter,
                               @RequestParam(required = false) String tanggalFilter,
                               Authentication auth, Model model, RedirectAttributes ra) {
        jadwalService.cariReminderMilik(id, auth.getName());

        LocalDate tglFilter = parseTanggal(tanggalFilter);
        YearMonth bulanAktif = parseBulan(bulan, tglFilter);
        String tabAktif = normalisasiTab(tab);

        if (jadwalForm.isKategoriJadwal()) {
            hasil.rejectValue("kategori", "tidakValid",
                    "Kategori pengingat harus Makan, Pengukuran, atau Lainnya.");
        } else {
            terapkanValidasiDomain(jadwalForm, hasil);
        }

        if (hasil.hasErrors()) {
            return tampilkan(model, auth.getName(), bulanAktif, tabAktif, anakIdFilter, tglFilter,
                    true, MODE_EDIT_REMINDER, id);
        }

        try {
            jadwalService.ubahReminder(id, jadwalForm, auth.getName());
        } catch (IllegalArgumentException ex) {
            hasil.rejectValue("kategori", "tidakValid", ex.getMessage());
            return tampilkan(model, auth.getName(), bulanAktif, tabAktif, anakIdFilter, tglFilter,
                    true, MODE_EDIT_REMINDER, id);
        }

        YearMonth tujuan = jadwalForm.getTanggal() != null
                ? YearMonth.from(jadwalForm.getTanggal()) : bulanAktif;
        ra.addFlashAttribute("pesanSukses", "Pengingat berhasil diperbarui.");
        return redirectKeState(tujuan, tabAktif, anakIdFilter, null);
    }

    /**
     * Mengaktifkan atau menonaktifkan pengingat milik orang tua yang login.
     *
     * @param id            id pengingat
     * @param bulan         bulan kalender aktif
     * @param tab           tab filter aktif
     * @param anakIdFilter  filter anak aktif
     * @param tanggalFilter filter tanggal aktif
     * @param auth          pengguna yang login
     * @param ra            flash attribute
     * @return redirect ke halaman jadwal
     */
    @PostMapping("/reminder/{id}/toggle")
    public String toggleReminder(@PathVariable Long id,
                                 @RequestParam(required = false) String bulan,
                                 @RequestParam(required = false) String tab,
                                 @RequestParam(required = false) Long anakIdFilter,
                                 @RequestParam(required = false) String tanggalFilter,
                                 Authentication auth, RedirectAttributes ra) {
        try {
            boolean aktif = jadwalService.toggleAktifReminder(id, auth.getName());
            ra.addFlashAttribute("pesanSukses", aktif ? "Pengingat diaktifkan." : "Pengingat dinonaktifkan.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("pesanGagal", ex.getMessage());
        }
        LocalDate tglFilter = parseTanggal(tanggalFilter);
        return redirectKeState(parseBulan(bulan, tglFilter), normalisasiTab(tab), anakIdFilter, tglFilter);
    }

    /**
     * Menghapus jadwal (Posyandu atau Imunisasi) milik orang tua yang login.
     *
     * @param id            id jadwal
     * @param bulan         bulan kalender aktif untuk redirect kembali
     * @param tab           tab filter aktif
     * @param anakIdFilter  filter anak aktif
     * @param tanggalFilter filter tanggal aktif
     * @param auth          pengguna yang login
     * @param ra            flash attribute
     * @return redirect ke halaman jadwal
     */
    @PostMapping("/jadwal/{id}/hapus")
    public String hapusJadwal(@PathVariable Long id,
                              @RequestParam(required = false) String bulan,
                              @RequestParam(required = false) String tab,
                              @RequestParam(required = false) Long anakIdFilter,
                              @RequestParam(required = false) String tanggalFilter,
                              Authentication auth, RedirectAttributes ra) {
        jadwalService.hapusJadwal(id, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Jadwal dihapus.");
        LocalDate tglFilter = parseTanggal(tanggalFilter);
        return redirectKeState(parseBulan(bulan, tglFilter), normalisasiTab(tab), anakIdFilter, tglFilter);
    }

    /**
     * Menghapus pengingat (sekali atau berulang) milik orang tua yang login.
     *
     * @param id            id pengingat
     * @param bulan         bulan kalender aktif untuk redirect kembali
     * @param tab           tab filter aktif
     * @param anakIdFilter  filter anak aktif
     * @param tanggalFilter filter tanggal aktif
     * @param auth          pengguna yang login
     * @param ra            flash attribute
     * @return redirect ke halaman jadwal
     */
    @PostMapping("/reminder/{id}/hapus")
    public String hapusReminder(@PathVariable Long id,
                                @RequestParam(required = false) String bulan,
                                @RequestParam(required = false) String tab,
                                @RequestParam(required = false) Long anakIdFilter,
                                @RequestParam(required = false) String tanggalFilter,
                                Authentication auth, RedirectAttributes ra) {
        jadwalService.hapusReminder(id, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Pengingat dihapus.");
        LocalDate tglFilter = parseTanggal(tanggalFilter);
        return redirectKeState(parseBulan(bulan, tglFilter), normalisasiTab(tab), anakIdFilter, tglFilter);
    }

    /**
     * Menandai satu notifikasi pengingat in-app sudah dibaca.
     *
     * @param id            id log pengingat
     * @param bulan         bulan kalender aktif
     * @param tab           tab filter aktif
     * @param anakIdFilter  filter anak aktif
     * @param tanggalFilter filter tanggal aktif
     * @param auth          pengguna yang login
     * @param ra            flash attribute
     * @return redirect ke halaman jadwal
     */
    @PostMapping("/notifikasi/{id}/baca")
    public String bacaNotifikasi(@PathVariable Long id,
                                 @RequestParam(required = false) String bulan,
                                 @RequestParam(required = false) String tab,
                                 @RequestParam(required = false) Long anakIdFilter,
                                 @RequestParam(required = false) String tanggalFilter,
                                 Authentication auth, RedirectAttributes ra) {
        jadwalService.tandaiNotifikasiDibaca(id, auth.getName());
        ra.addFlashAttribute("pesanSukses", "Notifikasi ditandai sudah dibaca.");
        LocalDate tglFilter = parseTanggal(tanggalFilter);
        return redirectKeState(parseBulan(bulan, tglFilter), normalisasiTab(tab), anakIdFilter, tglFilter);
    }

    /**
     * Menandai seluruh notifikasi pengingat in-app milik orang tua sudah dibaca.
     *
     * @param bulan         bulan kalender aktif
     * @param tab           tab filter aktif
     * @param anakIdFilter  filter anak aktif
     * @param tanggalFilter filter tanggal aktif
     * @param auth          pengguna yang login
     * @param ra            flash attribute
     * @return redirect ke halaman jadwal
     */
    @PostMapping("/notifikasi/baca-semua")
    public String bacaSemuaNotifikasi(@RequestParam(required = false) String bulan,
                                      @RequestParam(required = false) String tab,
                                      @RequestParam(required = false) Long anakIdFilter,
                                      @RequestParam(required = false) String tanggalFilter,
                                      Authentication auth, RedirectAttributes ra) {
        jadwalService.tandaiSemuaNotifikasiDibaca(auth.getName());
        ra.addFlashAttribute("pesanSukses", "Semua notifikasi ditandai sudah dibaca.");
        LocalDate tglFilter = parseTanggal(tanggalFilter);
        return redirectKeState(parseBulan(bulan, tglFilter), normalisasiTab(tab), anakIdFilter, tglFilter);
    }

    /**
     * Memicu pemeriksaan pengingat jatuh tempo secara manual untuk sinkronisasi langsung di halaman.
     *
     * @param bulan         bulan kalender aktif
     * @param tab           tab filter aktif
     * @param anakIdFilter  filter anak aktif
     * @param tanggalFilter filter tanggal aktif
     * @param ra            flash attribute
     * @return redirect ke halaman jadwal
     */
    @PostMapping("/proses-sekarang")
    public String prosesSekarang(@RequestParam(required = false) String bulan,
                                 @RequestParam(required = false) String tab,
                                 @RequestParam(required = false) Long anakIdFilter,
                                 @RequestParam(required = false) String tanggalFilter,
                                 RedirectAttributes ra) {
        int diproses = jadwalService.prosesReminderJatuhTempo();
        if (diproses > 0) {
            ra.addFlashAttribute("pesanSukses", diproses + " pengingat jatuh tempo berhasil diproses.");
        } else {
            ra.addFlashAttribute("pesanSukses", "Tidak ada pengingat jatuh tempo baru saat ini.");
        }
        LocalDate tglFilter = parseTanggal(tanggalFilter);
        return redirectKeState(parseBulan(bulan, tglFilter), normalisasiTab(tab), anakIdFilter, tglFilter);
    }

    private void terapkanValidasiDomain(JadwalForm form, BindingResult hasil) {
        Map<String, String> galat = jadwalService.validasiLengkap(form);
        for (Map.Entry<String, String> entry : galat.entrySet()) {
            if (!hasil.hasFieldErrors(entry.getKey())) {
                hasil.rejectValue(entry.getKey(), "tidakValid", entry.getValue());
            }
        }
    }

    private void isiModelDetailJadwal(Model model, Jadwal jadwal) {
        model.addAttribute("detailJadwal", jadwal);
        model.addAttribute("detailJadwalPosyandu", jadwal instanceof JadwalPosyandu jp ? jp : null);
        model.addAttribute("detailJadwalImunisasi", jadwal instanceof JadwalImunisasi ji ? ji : null);
        model.addAttribute("detailJadwalSudahLewat", jadwal.isSudahLewat(LocalDateTime.now(clock)));
    }

    private void isiModelDetailReminder(Model model, Reminder reminder, String email) {
        LocalDateTime sekarang = LocalDateTime.now(clock);
        model.addAttribute("detailReminder", reminder);
        model.addAttribute("detailReminderBerulang", reminder instanceof ReminderBerulang rb ? rb : null);
        model.addAttribute("detailReminderWaktuBerikutnya", reminder.hitungWaktuBerikutnya(sekarang).orElse(null));
        model.addAttribute("detailReminderJatuhTempo", reminder.isJatuhTempo(sekarang));
        model.addAttribute("detailReminderRiwayat", jadwalService.riwayatProsesReminder(reminder.getId(), email));
    }

    private String tampilkan(Model model, String email, YearMonth bulanAktif, String tabAktif,
                             Long anakIdFilter, LocalDate tanggalFilter,
                             boolean modalTerbuka, String modeEdit, Long idEdit) {
        model.addAttribute("activePage", "jadwal");
        model.addAttribute("judulHalaman", "Jadwal & Reminder");
        model.addAttribute("bulanAktif", bulanAktif.toString());
        model.addAttribute("bulanSebelumnya", bulanAktif.minusMonths(1).toString());
        model.addAttribute("bulanBerikutnya", bulanAktif.plusMonths(1).toString());
        model.addAttribute("labelBulan", bulanAktif.atDay(1).format(FORMAT_BULAN_LABEL));
        model.addAttribute("namaHari", NAMA_HARI);
        model.addAttribute("tabAktif", tabAktif);
        model.addAttribute("anakIdFilter", anakIdFilter);
        model.addAttribute("tanggalFilter", tanggalFilter);
        model.addAttribute("kalender", jadwalService.buatKalender(email, bulanAktif, anakIdFilter, tanggalFilter));
        model.addAttribute("daftarPengingat",
                jadwalService.daftarPengingatHalaman(email, tabAktif, anakIdFilter, tanggalFilter));
        model.addAttribute("ringkasan", jadwalService.ringkasanHalaman(email));
        model.addAttribute("notifikasiBelumDibaca", jadwalService.notifikasiBelumDibaca(email));
        model.addAttribute("pilihanPengulangan", Pengulangan.values());
        model.addAttribute("pilihanKategoriReminder", KategoriReminder.values());
        model.addAttribute("modalTerbuka", modalTerbuka);
        model.addAttribute("modeEdit", modeEdit);
        model.addAttribute("idEdit", idEdit);
        return TEMPLATE;
    }

    private String tentukanKategoriDefault(String tambah) {
        if (tambah == null) {
            return JadwalForm.KATEGORI_POSYANDU;
        }
        String kode = tambah.strip().toLowerCase(Locale.ROOT);
        if ("reminder".equals(kode)) {
            return KategoriReminder.MAKAN.name();
        }
        if ("imunisasi".equals(kode)) {
            return JadwalForm.KATEGORI_IMUNISASI;
        }
        return JadwalForm.KATEGORI_POSYANDU;
    }

    private String normalisasiTab(String tab) {
        if (tab == null || tab.isBlank()) {
            return "semua";
        }
        String bersih = tab.strip().toLowerCase(Locale.ROOT);
        if ("jadwal".equals(bersih) || "reminder".equals(bersih)) {
            return bersih;
        }
        return "semua";
    }

    private YearMonth parseBulan(String bulan, LocalDate tanggalFallback) {
        if (bulan != null && !bulan.isBlank()) {
            try {
                return YearMonth.parse(bulan.strip());
            } catch (DateTimeParseException e) {
                // Parameter bulan tidak valid, lanjutkan ke fallback
            }
        }
        if (tanggalFallback != null) {
            return YearMonth.from(tanggalFallback);
        }
        return YearMonth.now(clock);
    }

    private LocalDate parseTanggal(String tanggal) {
        if (tanggal != null && !tanggal.isBlank()) {
            try {
                return LocalDate.parse(tanggal.strip());
            } catch (DateTimeParseException e) {
                // Parameter tanggal tidak valid, abaikan filter tanggal
            }
        }
        return null;
    }

    private String redirectKeState(YearMonth bulan, String tab, Long anakId, LocalDate tanggal) {
        UriComponentsBuilder builder = UriComponentsBuilder.fromPath("/app/jadwal")
                .queryParam("bulan", bulan.toString());
        if ("jadwal".equals(tab) || "reminder".equals(tab)) {
            builder.queryParam("tab", tab);
        }
        if (anakId != null) {
            builder.queryParam("anakId", anakId);
        }
        if (tanggal != null) {
            builder.queryParam("tanggal", tanggal.toString());
        }
        return "redirect:" + builder.toUriString();
    }
}
