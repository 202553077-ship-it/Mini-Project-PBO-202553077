package com.klinik.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Model entitas Pasien yang mewarisi abstract class Person.
 */
public class Pasien extends Person {
    private String noRm;
    private String jenisKelamin;
    private LocalDate tanggalLahir;
    private String alamat;

    public Pasien() {
        super();
    }

    public Pasien(int id, String noRm, String nama, String jenisKelamin,
                  LocalDate tanggalLahir, String noTelepon, String alamat) {
        super(id, nama, noTelepon);
        this.noRm = noRm;
        this.jenisKelamin = jenisKelamin;
        this.tanggalLahir = tanggalLahir;
        this.alamat = alamat;
    }

    public String getNoRm() {
        return noRm;
    }

    public void setNoRm(String noRm) {
        this.noRm = noRm;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public LocalDate getTanggalLahir() {
        return tanggalLahir;
    }

    public void setTanggalLahir(LocalDate tanggalLahir) {
        this.tanggalLahir = tanggalLahir;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    @Override
    public String getRole() {
        return "Pasien";
    }

    @Override
    public String getKodeIdentitas() {
        return noRm;
    }

    @Override
    public String toString() {
        return noRm + " - " + getNama();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pasien)) return false;
        Pasien other = (Pasien) o;
        return getId() == other.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }
}
