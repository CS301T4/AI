package com.example.clientai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class GroqApiTest {

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String GROQ_API_URL = "https://api.groq.ai/v1/generate";
    private static final String GROQ_MODEL = "gpt-4o-mini"; // free-tier, good for reasoning

    public static void main(String[] args) {
        String apiKey = System.getenv("GROQ_API_KEY");

        if (apiKey == null || apiKey.isEmpty()) {
            System.err.println("GROQ_API_KEY environment variable not set!");
            return;
        }

        String prompt = "Generate a short financial advice summary.";

        try {
            URL url = new URL(GROQ_API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            // Build Groq request
            String body = mapper.writeValueAsString(new GroqRequest(GROQ_MODEL, prompt));

            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            System.out.println("HTTP status: " + status);

            if (status == 200) {
                JsonNode root = mapper.readTree(conn.getInputStream());
                String text = root.path("output_text").asText(""); // Groq returns output_text
                System.out.println("Generated text: " + text);
            } else {
                System.err.println("Groq API call failed, HTTP status: " + status);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Inner class for Groq request payload
    private static class GroqRequest {
        public final String model;
        public final String input;

        public GroqRequest(String model, String input) {
            this.model = model;
            this.input = input;
        }
    }
}
