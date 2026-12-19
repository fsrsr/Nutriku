package com.nutriku.menu.entity;

/**
 * Waktu makan untuk mengelompokkan menu rekomendasi: sarapan, makan siang, dan makan malam.
 */
public enum WaktuMakan {

    /** Menu untuk sarapan. */
    SARAPAN("Sarapan"),

    /** Menu untuk makan siang. */
    MAKAN_SIANG("Makan Siang"),

    /** Menu untuk makan malam. */
    MAKAN_MALAM("Makan Malam");

    private final String label;

    WaktuMakan(String label) {
        this.label = label;
    }

    /** @return label tampilan, contoh "Makan Siang" */
    public String getLabel() {
        return label;
    }
}