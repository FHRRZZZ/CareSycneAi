package com.klinik.ai;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.klinik.dokter.Dokter;
import com.klinik.rekammedis.RekamMedis;
import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.List;

public class GeminiClient {

    private static final String API_URL_TEMPLATE =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent?key=%s";

    private String apiKey;
    private final Gson gson = new Gson();
    private final HttpClient httpClient;

    public GeminiClient() {
        // 1. Coba dari environment variable
        this.apiKey = System.getenv("GEMINI_API_KEY");
        if (this.apiKey == null) {
            this.apiKey = System.getenv("GOOGLE_API_KEY");
        }
        // 2. Coba dari file api_key.txt
        if (this.apiKey == null || this.apiKey.trim().isEmpty()) {
            try {
                File file = new File("api_key.txt");
                if (file.exists()) {
                    String isi = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).trim();
                    if (!isi.isEmpty()) {
                        this.apiKey = isi;
                    }
                }
            } catch (Exception e) {
                // abaikan jika file tidak ada
            }
        }
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    }

    public GeminiClient(String apiKey) {
        this();
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            this.apiKey = apiKey;
        }
    }

    public String getApiKey() { return this.apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public boolean hasApiKey() { return this.apiKey != null && !this.apiKey.trim().isEmpty(); }

    // ===== METODE UTAMA: kirim prompt ke Gemini =====
    private String sendPrompt(String prompt, String systemInstruction) throws Exception {
        if (!this.hasApiKey()) {
            throw new IllegalStateException(
                "API Key Gemini belum diisi!\nSilakan buat file api_key.txt di folder aplikasi dan isi dengan API Key Anda.");
        }

        String url = String.format(API_URL_TEMPLATE, this.apiKey);

        // Bangun JSON body
        JsonObject body = new JsonObject();

        // System instruction (opsional)
        if (systemInstruction != null && !systemInstruction.isEmpty()) {
            JsonObject sysObj = new JsonObject();
            JsonArray sysParts = new JsonArray();
            JsonObject sysPart = new JsonObject();
            sysPart.addProperty("text", systemInstruction);
            sysParts.add((JsonElement) sysPart);
            sysObj.add("parts", (JsonElement) sysParts);
            body.add("systemInstruction", (JsonElement) sysObj);
        }

        // Contents (prompt user)
        JsonArray contents = new JsonArray();
        JsonObject contentObj = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();
        part.addProperty("text", prompt);
        parts.add((JsonElement) part);
        contentObj.add("parts", (JsonElement) parts);
        contents.add((JsonElement) contentObj);
        body.add("contents", (JsonElement) contents);

        // generationConfig
        JsonObject genConfig = new JsonObject();
        genConfig.addProperty("temperature", 0.3);
        body.add("generationConfig", (JsonElement) genConfig);

        String jsonBody = gson.toJson((JsonElement) body);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .timeout(Duration.ofSeconds(30))
            .build();

        HttpResponse<String> response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            String errorMsg = "Gemini API error (status " + response.statusCode() + ")";
            try {
                JsonObject errObj = gson.fromJson(response.body(), JsonObject.class);
                if (errObj.has("error")) {
                    errorMsg += ": " + errObj.getAsJsonObject("error").get("message").getAsString();
                }
            } catch (Exception ignored) {}
            throw new Exception(errorMsg);
        }

        // Parse respons
        JsonObject responseObj = gson.fromJson(response.body(), JsonObject.class);
        JsonArray candidates = responseObj.getAsJsonArray("candidates");
        if (candidates != null && candidates.size() > 0) {
            JsonObject content = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
            if (content != null) {
                JsonArray resParts = content.getAsJsonArray("parts");
                if (resParts != null && resParts.size() > 0) {
                    return resParts.get(0).getAsJsonObject().get("text").getAsString();
                }
            }
        }
        return "Tidak ada respons dari Gemini AI.";
    }

    // ===== FITUR 1: Rekomendasi Dokter =====
    public String dapatkanRekomendasiDokter(String keluhan, List<Dokter> daftarDokter) {
        StringBuilder sb = new StringBuilder();
        sb.append("Daftar dokter yang tersedia di klinik:\n");
        for (Dokter d : daftarDokter) {
            sb.append(String.format("- ID: %d | Nama: %s | Spesialisasi: %s | Jadwal: %s\n",
                d.getId(), d.getNama(), d.getSpesialisasi(), d.getJadwal()));
        }

        String systemInstruction =
            "Anda adalah Asisten Medis AI profesional untuk klinik kesehatan. " +
            "Tugas Anda adalah merekomendasikan dokter yang paling tepat berdasarkan keluhan pasien. " +
            "Berikan respons dalam Bahasa Indonesia yang ramah dan terstruktur. " +
            "Sebutkan nama dokter, spesialisasinya, dan jadwal praktiknya. " +
            "Berikan penjelasan singkat mengapa dokter tersebut cocok.";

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
            "Tugas Anda adalah menganalisis data rekam medis pasien dan memberikan saran medis. " +
            "Berikan respons dalam Bahasa Indonesia yang terstruktur dan mudah dipahami.";

        String prompt =
            "Data Rekam Medis Pasien:\n" +
            "Nama Pasien : " + namaPasien + "\n" +
            "Diagnosis   : " + diagnosis + "\n" +
            "Catatan     : " + catatan + "\n\n" +
            "Berikan:\n" +
            "1. Analisis singkat mengenai diagnosis tersebut\n" +
            "2. Saran perawatan dan pengobatan lanjutan\n" +
            "3. Gaya hidup yang disarankan untuk pasien\n" +
            "4. Apakah perlu dirujuk ke spesialisasi lain?";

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
        sb.append("Riwayat Rekam Medis:\n");
        for (int i = 0; i < list.size(); i++) {
            RekamMedis rm = list.get(i);
            sb.append(String.format("%d. Tanggal: %s | Diagnosis: %s\n",
                i + 1,
                rm.getTanggal() != null ? rm.getTanggal().toString() : "-",
                rm.getDiagnosis()));
            sb.append("   Catatan: ").append(rm.getCatatan()).append("\n\n");
        }

        String systemInstruction =
            "Anda adalah Asisten AI Analis Medis profesional. " +
            "Buat ringkasan klinis terstruktur berdasarkan riwayat rekam medis pasien dalam Bahasa Indonesia.";

        String prompt = sb.toString() + "\nBuat ringkasan kondisi pasien dan rekomendasi tindakan selanjutnya.";
        try {
            return sendPrompt(prompt, systemInstruction);
        } catch (Exception e) {
            e.printStackTrace();
            return "Gagal membuat ringkasan AI:\n" + e.getMessage();
        }
    }
}
