package com.klinik.rekammedis;

import java.util.Date;

public class RekamMedis {
    private int id;
    private int janjiId; 
    private int pasienId;
    private String diagnosis;
    private String catatan;
    private Date tanggal;

    private String namaPasien;

    public RekamMedis() {}

    public RekamMedis(int id, int janjiId, int pasienId, String diagnosis, String catatan, Date tanggal) {
        this.id = id;
        this.janjiId = janjiId;
        this.pasienId = pasienId;
        this.diagnosis = diagnosis;
        this.catatan = catatan;
        this.tanggal = tanggal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getJanjiId() { return janjiId; }
    public void setJanjiId(int janjiId) { this.janjiId = janjiId; }

    public int getPasienId() { return pasienId; }
    public void setPasienId(int pasienId) { this.pasienId = pasienId; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }

    public String getNamaPasien() { return namaPasien; }
    public void setNamaPasien(String namaPasien) { this.namaPasien = namaPasien; }
}

