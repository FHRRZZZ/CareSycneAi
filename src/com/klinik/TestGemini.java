package com.klinik;

import com.klinik.ai.GeminiClient;

public class TestGemini {
    public static void main(String[] args) {
        try {
            GeminiClient gemini = new GeminiClient();
            String res = gemini.dapatkanRekomendasiDokter("Demam tinggi", new java.util.ArrayList<>());
            System.out.println(res);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
