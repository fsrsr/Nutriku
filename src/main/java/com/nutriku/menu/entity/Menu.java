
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

@Entity
@Table(name = "menu")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(
        name = "tipe",
        discriminatorType = DiscriminatorType.STRING,
        length = 20
)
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

    @Column(name = "label_gizi", length = 255)
    protected String labelGizi;

    @OneToMany(
            mappedBy = "menu",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("id ASC")
    protected List<BahanMenu> bahanList = new ArrayList<>();

    protected Menu() {
    }

    protected Menu(String nama, String deskripsi,
                   WaktuMakan waktuMakan, double kalori,
                   String labelGizi) {
        this.nama = nama;
        this.deskripsi = deskripsi;
        this.waktuMakan = waktuMakan;
        this.kalori = kalori;
        this.labelGizi = labelGizi;
    }

    public abstract boolean cocokUntuk(KriteriaMenu k);

    public abstract String getSasaran();

    public List<String> getLabelList() {
        if (labelGizi == null || labelGizi.isBlank()) {
            return List.of();
        }

        return Arrays.stream(labelGizi.split(","))
                .map(String::strip)
                .filter(label -> !label.isEmpty())
                .toList();
    }

    public void tambahBahan(BahanMakanan bahan, double gram) {
        BahanMenu bahanMenu = new BahanMenu(bahan, gram);
        bahanMenu.setMenu(this);
        bahanList.add(bahanMenu);
    }

    public List<BahanMenu> getBahanList() {
        return Collections.unmodifiableList(bahanList);
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public String getFotoPath() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }

    public WaktuMakan getWaktuMakan() {
        return waktuMakan;
    }

    public void setWaktuMakan(WaktuMakan waktuMakan) {
        this.waktuMakan = waktuMakan;
    }

    public double getKalori() {
        return kalori;
    }

    public void setKalori(double kalori) {
        this.kalori = kalori;
    }

    public String getLabelGizi() {
        return labelGizi;
    }

    public void setLabelGizi(String labelGizi) {
        this.labelGizi = labelGizi;
    }
}
