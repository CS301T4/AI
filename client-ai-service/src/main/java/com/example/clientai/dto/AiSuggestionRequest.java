package com.example.clientai.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;

@Data
public class AiSuggestionRequest {
    
    @NotBlank(message = "Client name is required")
    private String clientName;
    
    @NotNull(message = "Age is required")
    @Min(value = 18, message = "Client must be at least 18 years old")
    private Integer age;
    
    private String clientProfile; // retail, premium, business, etc.
    
    @NotNull(message = "Accounts information is required")
    private List<AccountInfo> accounts;
    
    private Double monthlyIncome;
    private Double monthlyExpenses;
    private String financialGoals; // retirement, education, house, etc.
    private Integer investmentHorizon; // in years
    private String riskTolerance; // low, medium, high
    
    @Data
    public static class AccountInfo {
        private String accountType; // savings, checking, investment, etc.
        private Double balance;
        private Double interestRate;
        private String currency = "SGD";
    }
}