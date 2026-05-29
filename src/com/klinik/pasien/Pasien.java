package com.klinik.pasien;

import java.util.Date;

public class Pasien {
    private int id;
    private String nama;
    private Date tanggalLahir;
    private String jenisKelamin;
    private String noHp;
    private String alamat;

    public Pasien() {}

    public Pasien(int id, String nama, Date tanggalLahir, String jenisKelamin, String noHp, String alamat) {
        this.id = id;
        this.nama = nama;
        this.tanggalLahir = tanggalLahir;
        this.jenisKelamin = jenisKelamin;
        this.noHp = noHp;
        this.alamat = alamat;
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

    public Date getTanggalLahir() { 
        return tanggalLahir; 
    }
    public void setTanggalLahir(Date tanggalLahir) { 
        this.tanggalLahir = tanggalLahir;
    }

    public String getJenisKelamin() { 
        return jenisKelamin; 
    }
    public void setJenisKelamin(String jenisKelamin) { 
        this.jenisKelamin = jenisKelamin; 
    }

    public String getNoHp() { 
        return noHp; 
    }
    public void setNoHp(String noHp) { 
        this.noHp = noHp; 
    }

    public String getAlamat() { 
        return alamat; 
    }
    public void setAlamat(String alamat) { 
        this.alamat = alamat; 
    }

    @Override
    public String toString() {
        return nama + " (" + jenisKelamin + ", HP: " + noHp + ")";
    }
}

