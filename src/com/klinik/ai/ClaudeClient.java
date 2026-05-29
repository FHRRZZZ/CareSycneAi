package com.klinik.ai;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.klinik.dokter.Dokter;
import com.klinik.rekammedis.RekamMedis;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * ClaudeClient - Klien untuk Anthropic Claude AI API.
 * Menyediakan fitur rekomendasi dokter dan analisis rekam medis.
 */
public class ClaudeClient {

    private static final String API_URL   = "https://api.anthropic.com/v1/messages";
    private static final String API_MODEL = "claude-3-5-sonnet-20241022";

    private String apiKey;
    private final Gson gson = new Gson();
    private final HttpClient httpClient;

    public ClaudeClient() {
        this.apiKey = System.getenv("ANTHROPIC_API_KEY");
        if (this.apiKey == null) {
            this.apiKey = System.getenv("CLAUDE_API_KEY");
        }
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    }

    public ClaudeClient(String apiKey) {
        this();
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            this.apiKey = apiKey;
        }
    }

    public String getApiKey()            { return this.apiKey; }
    public void   setApiKey(String key)  { this.apiKey = key; }
    public boolean hasApiKey()           { return this.apiKey != null && !this.apiKey.trim().isEmpty(); }

    // ===== METODE UTAMA: kirim prompt ke Claude =====
    private String sendPrompt(String prompt, String systemInstruction) throws Exception {
        if (!this.hasApiKey()) {
            throw new IllegalStateException(
                "API Key Claude belum diisi!\nSilakan set environment variable ANTHROPIC_API_KEY.");
        }

        // Bangun JSON body
        JsonObject body = new JsonObject();
        body.addProperty("model", API_MODEL);
        body.addProperty("max_tokens", 1500);

        if (systemInstruction != null && !systemInstruction.isEmpty()) {
            body.addProperty("system", systemInstruction);
        }

        JsonArray messages = new JsonArray();
        JsonObject msgObj = new JsonObject();
        msgObj.addProperty("role", "user");
        msgObj.addProperty("content", prompt);
        messages.add((JsonElement) msgObj);
        body.add("messages", (JsonElement) messages);

        String jsonBody = gson.toJson((JsonElement) body);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_URL))
            .header("Content-Type", "application/json")
            .header("x-api-key", this.apiKey)
            .header("anthropic-version", "2023-06-01")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .timeout(Duration.ofSeconds(30))
            .build();

        HttpResponse<String> response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            String errorMsg = "Claude API error (status " + response.statusCode() + ")";
            try {
                JsonObject errObj = gson.fromJson(response.body(), JsonObject.class);
                if (errObj.has("error")) {
                    errorMsg += ": " + errObj.getAsJsonObject("error").get("message").getAsString();
                }
            } catch (Exception ignored) {}
            throw new Exception(errorMsg);
        }

        JsonObject responseObj = gson.fromJson(response.body(), JsonObject.class);
        JsonArray content = responseObj.getAsJsonArray("content");
        if (content != null && content.size() > 0) {
            return content.get(0).getAsJsonObject().get("text").getAsString();
        }
        return "Tidak ada respons dari Claude AI.";
    }

    // ===== FITUR 1: Rekomendasi Dokter =====
    public String dapatkanRekomendasiDokter(String keluhan, List<Dokter> daftarDokter) {
        StringBuilder sb = new StringBuilder();
        sb.append("Daftar dokter yang tersedia:\n");
        for (Dokter d : daftarDokter) {
            sb.append(String.format("- ID: %d | Nama: %s | Spesialisasi: %s | Jadwal: %s\n",
                d.getId(), d.getNama(), d.getSpesialisasi(), d.getJadwal()));
        }

        String systemInstruction =
            "Anda adalah Asisten Medis AI profesional untuk klinik kesehatan. " +
            "Rekomendasikan dokter yang paling tepat berdasarkan keluhan pasien. " +
            "Gunakan Bahasa Indonesia yang ramah, sopan, dan terstruktur.";

        String prompt = sb.toString() +
            "\nKeluhan Pasien:\n\"" + keluhan + "\"" +
            "\n\nRekomendasikan dokter terbaik dari daftar di atas untuk menangani keluhan ini.";

        try {
            return sendPrompt(prompt, systemInstruction);
        } catch (Exception e) {
            e.printStackTrace();
            return "Gagal mendapatkan rekomendasi AI:\n" + e.getMessage();
        }
    }

    // ===== FITUR 2: Analisis Rekam Medis =====
    public String buatAnalisisRekamMedis(String namaPasien, String diagnosis, String catatan) {
        String systemInstruction =
            "Anda adalah Asisten AI Analis Medis profesional. " +
            "Analisis data rekam medis dan berikan saran dalam Bahasa Indonesia.";

        String prompt =
            "Data Rekam Medis:\n" +
            "Nama Pasien : " + namaPasien + "\n" +
            "Diagnosis   : " + diagnosis + "\n" +
            "Catatan     : " + catatan + "\n\n" +
            "Berikan analisis singkat, saran perawatan, dan rekomendasi tindak lanjut.";

        try {
            return sendPrompt(prompt, systemInstruction);
        } catch (Exception e) {
            e.printStackTrace();
            return "Gagal membuat analisis AI:\n" + e.getMessage();
        }
    }

    // Backward-compat: versi lama pakai List<RekamMedis>
    public String buatRingkasanRekamMedis(String namaPasien, List<RekamMedis> list) {
        if (list.isEmpty()) {
            return "Pasien " + namaPasien + " belum memiliki riwayat rekam medis.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Nama Pasien: ").append(namaPasien).append("\n\n");
        for (int i = 0; i < list.size(); i++) {
            RekamMedis rm = list.get(i);
            sb.append(String.format("%d. Tanggal: %s | Diagnosis: %s\n   Catatan: %s\n\n",
                i + 1,
                rm.getTanggal() != null ? rm.getTanggal().toString() : "-",
                rm.getDiagnosis(),
                rm.getCatatan()));
        }

        String prompt = sb.toString() + "\nBuat ringkasan kondisi dan rekomendasi tindakan selanjutnya.";
        try {
            return sendPrompt(prompt, "Anda adalah Asisten AI Analis Medis. Buat ringkasan dalam Bahasa Indonesia.");
        } catch (Exception e) {
            e.printStackTrace();
            return "Gagal membuat ringkasan AI:\n" + e.getMessage();
        }
    }
}
