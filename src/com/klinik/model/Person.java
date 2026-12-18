package com.klinik.model;

/**
 * Abstract superclass Person untuk menerapkan konsep OOP:
 * Encapsulation, Inheritance, Abstraction, dan Polymorphism.
 */
public abstract class Person {
    private int id;
    private String nama;
    private String noTelepon;

    protected Person() {
    }

    protected Person(int id, String nama, String noTelepon) {
        this.id = id;
        this.nama = nama;
        this.noTelepon = noTelepon;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoTelepon() {
        return noTelepon;
    }

    public void setNoTelepon(String noTelepon) {
        this.noTelepon = noTelepon;
    }

    public abstract String getRole();

    public abstract String getKodeIdentitas();

    public String getSummary() {
        return "[" + getRole() + "] " + getKodeIdentitas() + " - " + nama;
    }
}
