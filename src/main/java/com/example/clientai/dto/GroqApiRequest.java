package com.example.clientai.dto;

import lombok.Data;

@Data
public class GroqApiRequest {
    private final String model = "gpt-4o-mini"; // free-tier, financial reasoning
    private String input;

    public GroqApiRequest(String input) {
        this.input = input;
    }
}
