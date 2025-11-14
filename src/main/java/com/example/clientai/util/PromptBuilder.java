package com.example.clientai.util;

import com.example.clientai.dto.AiSuggestionRequest;

public class PromptBuilder {

    public static String buildPrompt(AiSuggestionRequest req) {   // <-- static here

        return """
                Client: %s
                Age: %d
                Profile: %s
                Income: %.2f
                Expenses: %.2f
                Goals: %s
                Investment Horizon: %d years
                Risk: %s
                """.formatted(
                req.getClientName(),
                req.getAge(),
                req.getClientProfile(),
                req.getMonthlyIncome(),
                req.getMonthlyExpenses(),
                req.getFinancialGoals(),
                req.getInvestmentHorizon(),
                req.getRiskTolerance()
        );
    }
}
