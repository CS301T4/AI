package com.example.clientai.service;

import com.example.clientai.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Service
public class AiSuggestionService {

    @Value("${gemini.api.model:gemini-pro}")
    private String model;

    @Value("${gemini.api.key}")
    private String apiKey;

    private final WebClient geminiWebClient;

    public AiSuggestionService(WebClient geminiWebClient) {
        this.geminiWebClient = geminiWebClient;
    }

    public Mono<AiSuggestionResponse> getFinancialSuggestion(AiSuggestionRequest request) {
        String prompt = buildFinancialSuggestionPrompt(request);
        
        GeminiApiRequest geminiRequest = createGeminiRequest(prompt);

        return callGeminiApi(geminiRequest)
                .map(this::parseGeminiResponse)
                .onErrorResume(throwable -> {
                    System.err.println("Gemini API Error: " + throwable.getMessage());
                    return Mono.just(createFallbackResponse(request));
                });
    }

    public Mono<AiSuggestionResponse> draftClientCommunication(AiSuggestionRequest request) {
        String prompt = buildCommunicationPrompt(request);
        
        GeminiApiRequest geminiRequest = createGeminiRequest(prompt);

        return callGeminiApi(geminiRequest)
                .map(response -> new AiSuggestionResponse(
                    response, 
                    "AI-generated communication draft", 
                    "Review and customize before sending", 
                    "Client engagement"
                ))
                .onErrorReturn(new AiSuggestionResponse(
                    "Dear " + request.getClientName() + ",\n\nWe appreciate your business with Scrooge Global Bank. Please contact your relationship manager to discuss personalized financial solutions.\n\nBest regards,\nScrooge Global Bank Team",
                    "Fallback communication template",
                    "N/A",
                    "Manual review required"
                ));
    }

    private GeminiApiRequest createGeminiRequest(String prompt) {
        GeminiApiRequest geminiRequest = new GeminiApiRequest();
        GeminiApiRequest.Content content = new GeminiApiRequest.Content();
        GeminiApiRequest.Part part = new GeminiApiRequest.Part();
        part.setText(prompt);
        content.setParts(List.of(part));
        geminiRequest.setContents(List.of(content));
        
        // Increase max tokens for complete responses
        GeminiApiRequest.GenerationConfig generationConfig = new GeminiApiRequest.GenerationConfig();
        generationConfig.setTemperature(0.7);
        generationConfig.setMaxOutputTokens(2000); // Increased from 800
        generationConfig.setTopP(0.8);
        generationConfig.setTopK(40);
        geminiRequest.setGenerationConfig(generationConfig);
        
        return geminiRequest;
    }   

    private String buildFinancialSuggestionPrompt(AiSuggestionRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a financial advisor at Scrooge Global Bank. Analyze the client's financial situation and provide specific, actionable recommendations. ");
        prompt.append("Be professional and provide calculations where possible.\n\n");
        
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
        for (AiSuggestionRequest.AccountInfo account : request.getAccounts()) {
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

    private String buildCommunicationPrompt(AiSuggestionRequest request) {
        double totalBalance = request.getAccounts().stream()
                .mapToDouble(account -> account.getBalance())
                .sum();

        return String.format(
            "Draft a professional email to client %s regarding personalized financial recommendations from Scrooge Global Bank. " +
            "Client details: %d years old, %s profile, SGD %,.2f total savings. " +
            "Financial goals: %s. Risk tolerance: %s. Investment horizon: %d years. " +
            "Write in a professional, helpful tone offering personalized banking solutions. " +
            "Keep it concise (150-200 words) and include a call-to-action for follow-up.",
            request.getClientName(),
            request.getAge(),
            request.getClientProfile(),
            totalBalance,
            request.getFinancialGoals(),
            request.getRiskTolerance(),
            request.getInvestmentHorizon()
        );
    }

    private Mono<String> callGeminiApi(GeminiApiRequest request) {
        // Correct Gemini API endpoint format
        String url = String.format("/models/%s:generateContent?key=%s", model, apiKey);

        System.out.println("Calling Gemini API with URL: " + url);
        
        return geminiWebClient.post()
                .uri(url)
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .map(this::extractResponseText)
                .doOnNext(response -> System.out.println("Gemini Response: " + response))
                .doOnError(error -> {
                    System.err.println("Gemini API Error: " + error.getMessage());
                    System.err.println("URL used: " + url);
                });
    }

    private String extractResponseText(Map<String, Object> response) {
        try {
            System.out.println("Raw Gemini Response: " + response);
            
            if (response.containsKey("error")) {
                Map<String, Object> error = (Map<String, Object>) response.get("error");
                return "Gemini API Error: " + error.get("message");
            }
            
            List<Map<String, Object>> candidates = (List<Map<String, Object>>) response.get("candidates");
            if (candidates == null || candidates.isEmpty()) {
                return "No response generated from Gemini API";
            }
            
            Map<String, Object> firstCandidate = candidates.get(0);
            Map<String, Object> content = (Map<String, Object>) firstCandidate.get("content");
            List<Map<String, String>> parts = (List<Map<String, String>>) content.get("parts");
            
            return parts.get(0).get("text");
        } catch (Exception e) {
            System.err.println("Error parsing Gemini response: " + e.getMessage());
            return "Error parsing Gemini API response: " + e.getMessage();
        }
    }

    private AiSuggestionResponse parseGeminiResponse(String geminiResponse) {
        return new AiSuggestionResponse(
            geminiResponse,
            "AI analysis based on client profile and Scrooge Global Bank products",
            "High-Yield Savings, Investment Portfolio, Premium Accounts",
            "Customized financial growth strategy"
        );
    }

    private AiSuggestionResponse createFallbackResponse(AiSuggestionRequest request) {
        double totalBalance = request.getAccounts().stream()
                .mapToDouble(account -> account.getBalance())
                .sum();

        String fallbackSuggestion = String.format(
            "Based on your %s profile (%d years old, SGD %,.2f total savings), " +
            "we recommend:\n\n" +
            "1. High-Yield Savings Account (3.2%% interest) for emergency funds\n" +
            "2. Diversified Investment Portfolio for long-term growth\n" +
            "3. Regular review with your relationship manager\n\n" +
            "Please contact Scrooge Global Bank for personalized financial advice.",
            request.getClientProfile(),
            request.getAge(),
            totalBalance
        );

        return new AiSuggestionResponse(
            fallbackSuggestion,
            "Analysis based on standard banking products",
            "High-Yield Savings, Investment Portfolio",
            "Contact relationship manager for detailed projections"
        );
    }
}