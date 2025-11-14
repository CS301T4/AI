package com.example.clientai.dto;

import lombok.Data;
import java.util.List;

@Data
public class AiSuggestionRequest {
    private String clientName;
    private int age;
    private String clientProfile;
    private double monthlyIncome;
    private double monthlyExpenses;
    private String financialGoals;
    private int investmentHorizon;
    private String riskTolerance;
    private List<AccountInfo> accounts;

    @Data
    public static class AccountInfo {
        private String accountType;
        private double balance;
        private double interestRate;
        private String currency;
    }
}
