package com.nutriku.menu.entity;

import com.nutriku.common.entity.BaseEntity;
import com.nutriku.menu.dto.KriteriaMenu;
import com.nutriku.nutrisi.entity.BahanMakanan;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Menu makanan. Induk abstract dari {@link MenuBalita} dan {@link MenuIbuMenyusui},
 * disimpan di satu tabel menu dengan kolom diskriminator "tipe".
 * Setiap turunan menentukan sendiri aturan kecocokannya terhadap {@link KriteriaMenu}.
 */
@Entity
@Table(name = "menu")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipe", discriminatorType = DiscriminatorType.STRING, length = 20)
public abstract class Menu extends BaseEntity {

    @Column(nullable = false, length = 120)
    protected String nama;

    @Column(length = 500)
    protected String deskripsi;

    @Column(name = "foto_path", length = 255)
    protected String fotoPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "waktu_makan", nullable = false, length = 20)
    protected WaktuMakan waktuMakan;

    @Column(nullable = false)
    protected double kalori;

    /** Label gizi utama, dipisah koma, contoh "Protein, Zat Besi". */
    @Column(name = "label_gizi", length = 255)
    protected String labelGizi;

    @OneToMany(mappedBy = "menu", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    protected List<BahanMenu> bahanList = new ArrayList<>();

    /** Konstruktor kosong untuk JPA. */
    protected Menu() {
    }

    /**
     * @param nama       nama menu
     * @param deskripsi  deskripsi singkat menu
     * @param waktuMakan waktu makan menu ini disajikan
     * @param kalori     jumlah kalori
     * @param labelGizi  label gizi utama dipisah koma
     */
    protected Menu(String nama, String deskripsi, WaktuMakan waktuMakan, double kalori, String labelGizi) {
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.waktuMakan = waktuMakan;
        this.kalori = kalori;
        this.labelGizi = labelGizi;
    }

    /**
     * Memeriksa apakah menu ini cocok untuk pengguna. Aturannya ditentukan oleh turunan.
     *
     * @param k kriteria pengguna
     * @return true jika menu cocok
     */
    public abstract boolean cocokUntuk(KriteriaMenu k);

    /** @return sasaran menu, contoh "Balita" atau "Ibu Menyusui" */
    public abstract String getSasaran();

    /** @return label gizi sebagai daftar, kosong jika belum diisi */
    public List<String> getLabelList() {
        if (labelGizi == null || labelGizi.isBlank()) {
            return List.of();
        }
        return Arrays.stream(labelGizi.split(","))
                .map(String::strip)
                .filter(label -> !label.isEmpty())
                .toList();
    }

    /**
     * Menambahkan bahan ke menu ini dan memasang menu ini sebagai pemiliknya.
     *
     * @param bahan bahan makanan
     * @param gram  berat bahan dalam gram
     */
    public void tambahBahan(BahanMakanan bahan, double gram) {
        BahanMenu bahanMenu = new BahanMenu(bahan, gram);
        bahanMenu.setMenu(this);
        bahanList.add(bahanMenu);
    }

    /** @return daftar bahan menu (tidak bisa diubah langsung) */
    public List<BahanMenu> getBahanList() {
        return Collections.unmodifiableList(bahanList);
    }

    /** @return nama menu */
    public String getNama() {
        return nama;
    }

    /** @param nama nama menu baru */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return deskripsi menu */
    public String getDeskripsi() {
        return deskripsi;
    }

    /** @param deskripsi deskripsi menu baru */
    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    /** @return path foto menu relatif terhadap folder upload, null jika belum ada */
    public String getFotoPath() {
        return fotoPath;
    }

    /** @param fotoPath path foto menu baru */
    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }

    /** @return waktu makan menu ini */
    public WaktuMakan getWaktuMakan() {
        return waktuMakan;
    }

    /** @param waktuMakan waktu makan baru */
    public void setWaktuMakan(WaktuMakan waktuMakan) {
        this.waktuMakan = waktuMakan;
    }

    /** @return jumlah kalori */
    public double getKalori() {
        return kalori;
    }

    /** @param kalori jumlah kalori baru */
    public void setKalori(double kalori) {
        this.kalori = kalori;
    }

    /** @return label gizi mentah, dipisah koma */
    public String getLabelGizi() {
        return labelGizi;
    }

    /** @param labelGizi label gizi baru, dipisah koma */
    public void setLabelGizi(String labelGizi) {
        this.labelGizi = labelGizi;
    }
}