package com.klinik.dokter;
/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.klinik.dokter.Spesialisasi
 */


public class Spesialisasi {
    private int id;
    private String nama;
    private String deskripsi;

    public Spesialisasi() {
    }

    public Spesialisasi(int n, String string, String string2) {
        this.id = n;
        this.nama = string;
        this.deskripsi = string2;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int n) {
        this.id = n;
    }

    public String getNama() {
        return this.nama;
    }

    public void setNama(String string) {
        this.nama = string;
    }

    public String getDeskripsi() {
        return this.deskripsi;
    }

    public void setDeskripsi(String string) {
        this.deskripsi = string;
    }

    public String toString() {
        return this.nama;
    }
}

