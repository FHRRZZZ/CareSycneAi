package com.klinik.janjitemu;

import java.util.Date;

public class JanjiTemu {
    private int id;
    private int pasienId;
    private int dokterId;
    private Date tanggal;
    private String keluhan;
    private String status;
    
    private String namaPasien;
    private String namaDokter;

    public JanjiTemu() {}

    public JanjiTemu(int id, int pasienId, int dokterId, Date tanggal, String keluhan, String status) {
        this.id = id;
        this.pasienId = pasienId;
        this.dokterId = dokterId;
        this.tanggal = tanggal;
        this.keluhan = keluhan;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPasienId() { return pasienId; }
    public void setPasienId(int pasienId) { this.pasienId = pasienId; }

    public int getDokterId() { return dokterId; }
    public void setDokterId(int dokterId) { this.dokterId = dokterId; }

    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }

    public String getKeluhan() { return keluhan; }
    public void setKeluhan(String keluhan) { this.keluhan = keluhan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNamaPasien() { return namaPasien; }
    public void setNamaPasien(String namaPasien) { this.namaPasien = namaPasien; }

    public String getNamaDokter() { return namaDokter; }
    public void setNamaDokter(String namaDokter) { this.namaDokter = namaDokter; }

    @Override
    public String toString() {
        return "Janji #" + id + ": " + (namaPasien != null ? namaPasien : "") + 
               " dengan " + (namaDokter != null ? namaDokter : "") + " (" + status + ")";
    }
}

