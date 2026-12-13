package com.nutriku.auth.entity;

/**
 * Peran pengguna Nutriku.
 */
public enum Role {

    /** Orang tua / ibu menyusui. */
    ORANG_TUA("Orang Tua"),

    /** Admin / kader posyandu. */
    ADMIN("Admin / Kader");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    /**
     * @return label peran untuk tampilan
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return nama authority Spring Security, contoh "ROLE_ADMIN"
     */
    public String getAuthority() {
        return "ROLE_" + name();
    }

    /**
     * Mengubah teks dari form menjadi Role, tanpa membedakan huruf besar/kecil.
     *
     * @param teks nilai dari form, contoh "ORANG_TUA" atau "admin"
     * @return role yang cocok, atau null jika teks tidak dikenal
     */
    public static Role dariTeks(String teks) {
        if (teks == null) {
            return null;
        }
        for (Role role : values()) {
            if (role.name().equalsIgnoreCase(teks.trim())) {
                return role;
            }
        }
        return null;
    }
}
