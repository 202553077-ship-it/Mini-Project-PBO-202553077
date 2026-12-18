package com.klinik.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Model entitas Kunjungan / Rekam Medis yang menghubungkan Pasien dan Dokter.
 */
public class Kunjungan {
    private int idKunjungan;
    private int idPasien;
    private int idDokter;
    private LocalDate tanggalKunjungan;
    private String keluhan;
    private String diagnosa;
    private String tindakanObat;
    private BigDecimal biaya;

    // Field hasil JOIN untuk tampilan antarmuka
    private String noRmPasien;
    private String namaPasien;
    private String namaDokter;
    private String spesialisDokter;

    public Kunjungan() {
    }

    public Kunjungan(int idKunjungan, int idPasien, int idDokter, LocalDate tanggalKunjungan,
                     String keluhan, String diagnosa, String tindakanObat, BigDecimal biaya) {
        this.idKunjungan = idKunjungan;
        this.idPasien = idPasien;
        this.idDokter = idDokter;
        this.tanggalKunjungan = tanggalKunjungan;
        this.keluhan = keluhan;
        this.diagnosa = diagnosa;
        this.tindakanObat = tindakanObat;
        this.biaya = biaya;
    }

    public int getIdKunjungan() {
        return idKunjungan;
    }

    public void setIdKunjungan(int idKunjungan) {
        this.idKunjungan = idKunjungan;
    }

    public int getIdPasien() {
        return idPasien;
    }

    public void setIdPasien(int idPasien) {
        this.idPasien = idPasien;
    }

    public int getIdDokter() {
        return idDokter;
    }

    public void setIdDokter(int idDokter) {
        this.idDokter = idDokter;
    }

    public LocalDate getTanggalKunjungan() {
        return tanggalKunjungan;
    }

    public void setTanggalKunjungan(LocalDate tanggalKunjungan) {
        this.tanggalKunjungan = tanggalKunjungan;
    }

    public String getKeluhan() {
        return keluhan;
    }

    public void setKeluhan(String keluhan) {
        this.keluhan = keluhan;
    }

    public String getDiagnosa() {
        return diagnosa;
    }

    public void setDiagnosa(String diagnosa) {
        this.diagnosa = diagnosa;
    }

    public String getTindakanObat() {
        return tindakanObat;
    }

    public void setTindakanObat(String tindakanObat) {
        this.tindakanObat = tindakanObat;
    }

    public BigDecimal getBiaya() {
        return biaya;
    }

    public void setBiaya(BigDecimal biaya) {
        this.biaya = biaya;
    }

    public String getNoRmPasien() {
        return noRmPasien;
    }

    public void setNoRmPasien(String noRmPasien) {
        this.noRmPasien = noRmPasien;
    }

    public String getNamaPasien() {
        return namaPasien;
    }

    public void setNamaPasien(String namaPasien) {
        this.namaPasien = namaPasien;
    }

    public String getNamaDokter() {
        return namaDokter;
    }

    public void setNamaDokter(String namaDokter) {
        this.namaDokter = namaDokter;
    }

    public String getSpesialisDokter() {
        return spesialisDokter;
    }

    public void setSpesialisDokter(String spesialisDokter) {
        this.spesialisDokter = spesialisDokter;
    }
}
