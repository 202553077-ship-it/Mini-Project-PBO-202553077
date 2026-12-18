package com.klinik.model;

import java.util.Objects;

/**
 * Model entitas Dokter yang mewarisi abstract class Person.
 */
public class Dokter extends Person {
    private String kodeDokter;
    private String spesialis;
    private String jadwalPraktik;

    public Dokter() {
        super();
    }

    public Dokter(int id, String kodeDokter, String nama, String spesialis,
                  String noTelepon, String jadwalPraktik) {
        super(id, nama, noTelepon);
        this.kodeDokter = kodeDokter;
        this.spesialis = spesialis;
        this.jadwalPraktik = jadwalPraktik;
    }

    public String getKodeDokter() {
        return kodeDokter;
    }

    public void setKodeDokter(String kodeDokter) {
        this.kodeDokter = kodeDokter;
    }

    public String getSpesialis() {
        return spesialis;
    }

    public void setSpesialis(String spesialis) {
        this.spesialis = spesialis;
    }

    public String getJadwalPraktik() {
        return jadwalPraktik;
    }

    public void setJadwalPraktik(String jadwalPraktik) {
        this.jadwalPraktik = jadwalPraktik;
    }

    @Override
    public String getRole() {
        return "Dokter";
    }

    @Override
    public String getKodeIdentitas() {
        return kodeDokter;
    }

    @Override
    public String toString() {
        return getNama() + " (" + spesialis + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Dokter)) return false;
        Dokter other = (Dokter) o;
        return getId() == other.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
