package com.example.clientai.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.example.clientai.dto.AiSuggestionRequest;
import com.example.clientai.dto.AiSuggestionResponse;
import com.example.clientai.dto.AiSuggestionRequest.AccountInfo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FinancialSuggestionLambda implements RequestHandler<AiSuggestionRequest, AiSuggestionResponse> {

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String GROQ_MODEL = "llama-3.3-70b-versatile";
    private static final String GROQ_API_URL = "https://api.groq.com/openai/v1/chat/completions";

    @Override
    public AiSuggestionResponse handleRequest(AiSuggestionRequest request, Context context) {
        String apiKey = System.getenv("GROQ_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            throw new RuntimeException("GROQ_API_KEY environment variable not set!");
        }

        // Build detailed financial prompt (from Spring AiSuggestionService)
        String prompt = buildFinancialPrompt(request);

        // Call Groq API
        return callGroqApi(prompt, apiKey, context, request);
    }

    private String buildFinancialPrompt(AiSuggestionRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a financial advisor at Scrooge Global Bank, your name is John Scrooge. Analyze the client's financial situation and write an email to provide actionable recommendations. Separate it into recommendation, risk analysis, and suggested next steps. Your contact info can be random and made up.\n\n");

        prompt.append("CLIENT PROFILE:\n");
        prompt.append("- Name: ").append(request.getClientName()).append("\n");
        prompt.append("- Age: ").append(request.getAge()).append("\n");
        prompt.append("- Client Profile: ").append(request.getClientProfile()).append("\n");
        prompt.append("- Financial Goals: ").append(request.getFinancialGoals()).append("\n");
        prompt.append("- Risk Tolerance: ").append(request.getRiskTolerance()).append("\n");
        prompt.append("- Investment Horizon: ").append(request.getInvestmentHorizon()).append(" years\n");
        prompt.append("- Monthly Income: SGD ").append(request.getMonthlyIncome()).append("\n");
        prompt.append("- Monthly Expenses: SGD ").append(request.getMonthlyExpenses()).append("\n");

        prompt.append("\nCURRENT ACCOUNTS:\n");
        double totalBalance = 0;
        for (AccountInfo account : request.getAccounts()) {
            prompt.append("- ").append(account.getAccountType()).append(": SGD ")
                  .append(String.format("%,.2f", account.getBalance()))
                  .append(" at ").append(account.getInterestRate()).append("% interest\n");
            totalBalance += account.getBalance();
        }
        prompt.append("- TOTAL BALANCE: SGD ").append(String.format("%,.2f", totalBalance)).append("\n");

        prompt.append("\nPlease provide:\n");
        prompt.append("1. Specific product recommendations from Scrooge Global Bank\n");
        prompt.append("2. Expected outcomes with calculations\n");
        prompt.append("3. Clear reasoning for each suggestion\n");
        prompt.append("4. Format the response in a professional manner\n\n");

        prompt.append("Focus on helping the client achieve their financial goals: ").append(request.getFinancialGoals());

        return prompt.toString();
    }

    private AiSuggestionResponse callGroqApi(String prompt, String apiKey, Context context, AiSuggestionRequest request) {
        AiSuggestionResponse response = new AiSuggestionResponse();

        try {
            URL url = new URL(GROQ_API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            Map<String, Object> bodyMap = new HashMap<>();
            bodyMap.put("model", GROQ_MODEL);

            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMessage = new HashMap<>();
            userMessage.put("role", "user");
            userMessage.put("content", prompt);
            messages.add(userMessage);
            bodyMap.put("messages", messages);

            bodyMap.put("temperature", 0.7);
            bodyMap.put("max_tokens", 2000);

            String body = mapper.writeValueAsString(bodyMap);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            if (status == 200) {
                JsonNode root = mapper.readTree(conn.getInputStream());
                String text = root.path("choices").get(0).path("message").path("content").asText("");

                response.setSummary(text);

            } else {
                response = createFallbackResponse(request);
                context.getLogger().log("Groq API HTTP status: " + status + ". Using fallback response.");
            }

        } catch (Exception e) {
            context.getLogger().log("Error calling Groq API: " + e.getMessage());
            response = createFallbackResponse(request);
        }

        return response;
    }

private AiSuggestionResponse createFallbackResponse(AiSuggestionRequest request) {
    double totalBalance = request.getAccounts().stream()
            .mapToDouble(AccountInfo::getBalance)
            .sum();

    String fallbackSuggestion = String.format(
            "Based on your %s profile (%d years old, SGD %,.2f total savings), we recommend:\n" +
            "1. High-Yield Savings Account (3.2%% interest) for emergency funds\n" +
            "2. Diversified Investment Portfolio for long-term growth\n" +
            "3. Regular review with your relationship manager\n\n" +
            "Please contact Scrooge Global Bank for personalized financial advice.",
            request.getClientProfile(),
            request.getAge(),
            totalBalance
    );

    // Create empty AiSuggestionResponse and only set summary
    AiSuggestionResponse response = new AiSuggestionResponse();
    response.setSummary(fallbackSuggestion);
    return response;
}

}
