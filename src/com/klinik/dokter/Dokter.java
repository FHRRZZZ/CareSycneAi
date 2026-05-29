package com.klinik.dokter;

public class Dokter {
    private int id;
    private String spesialisasi;
    private String nama;
    private String noHp;
    private String jadwal;

    public Dokter() {}

    public Dokter(int id, String spesialisasi, String nama, String noHp, String jadwal) {
        this.id = id;
        this.spesialisasi = spesialisasi;
        this.nama = nama;
        this.noHp = noHp;
        this.jadwal = jadwal;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSpesialisasi() { return spesialisasi; }
    public void setSpesialisasi(String spesialisasi) { this.spesialisasi = spesialisasi; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getJadwal() { return jadwal; }
    public void setJadwal(String jadwal) { this.jadwal = jadwal; }

    @Override
    public String toString() {
        if (spesialisasi != null && !spesialisasi.isEmpty()) {
            return nama + " (" + spesialisasi + ")";
        }
        return nama;
    }
}

