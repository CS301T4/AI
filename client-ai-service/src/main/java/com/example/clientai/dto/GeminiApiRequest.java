package com.example.clientai.dto;

import lombok.Data;
import java.util.List;

@Data
public class GeminiApiRequest {
    private List<Content> contents;
    private GenerationConfig generationConfig;

    @Data
    public static class Content {
        private List<Part> parts;
    }

    @Data
    public static class Part {
        private String text;
    }

    @Data
    public static class GenerationConfig {
        private Double temperature;
        private Integer maxOutputTokens;
        private Double topP;
        private Integer topK;
    }
}