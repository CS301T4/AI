package com.example.clientai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiSuggestionResponse {
    private String suggestion;
    private String reasoning;
    private String recommendedProducts;
    private String estimatedOutcome;
}
