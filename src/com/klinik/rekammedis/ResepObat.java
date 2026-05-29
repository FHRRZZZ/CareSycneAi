package com.klinik.rekammedis;

public class ResepObat {
    private int id;
    private int rekamId;
    private String namaObat;
    private String dosis;
    private String aturanPakai;

    public ResepObat() {}

    public ResepObat(int id, int rekamId, String namaObat, String dosis, String aturanPakai) {
        this.id = id;
        this.rekamId = rekamId;
        this.namaObat = namaObat;
        this.dosis = dosis;
        this.aturanPakai = aturanPakai;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRekamId() { return rekamId; }
    public void setRekamId(int rekamId) { this.rekamId = rekamId; }

    public String getNamaObat() { return namaObat; }
    public void setNamaObat(String namaObat) { this.namaObat = namaObat; }

    public String getDosis() { return dosis; }
    public void setDosis(String dosis) { this.dosis = dosis; }

    public String getAturanPakai() { return aturanPakai; }
    public void setAturanPakai(String aturanPakai) { this.aturanPakai = aturanPakai; }
}

