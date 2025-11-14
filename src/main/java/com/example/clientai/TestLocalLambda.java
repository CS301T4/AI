package com.example.clientai;

import com.amazonaws.services.lambda.runtime.ClientContext;
import com.amazonaws.services.lambda.runtime.CognitoIdentity;
import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.example.clientai.dto.AiSuggestionRequest;
import com.example.clientai.dto.AiSuggestionRequest.AccountInfo;
import com.example.clientai.dto.AiSuggestionResponse;
import com.example.clientai.lambda.FinancialSuggestionLambda;

import java.util.List;

public class TestLocalLambda {

    public static void main(String[] args) {
        // 1️⃣ Read API key from env
        String groqKey = System.getenv("GROQ_API_KEY");
        if (groqKey == null || groqKey.isEmpty()) {
            System.err.println("GROQ_API_KEY environment variable not set!");
            return;
        }

        FinancialSuggestionLambda lambda = new FinancialSuggestionLambda();

        // 2️⃣ Build request
        AiSuggestionRequest req = new AiSuggestionRequest();
        req.setClientName("Marina");
        req.setAge(22);
        req.setClientProfile("Student");
        req.setMonthlyIncome(1200.0);
        req.setMonthlyExpenses(800.0);
        req.setFinancialGoals("Save for school");
        req.setInvestmentHorizon(3);
        req.setRiskTolerance("Low");

        AccountInfo acc = new AccountInfo();
        acc.setAccountType("Savings");
        acc.setBalance(2500.0);
        acc.setInterestRate(2.4);
        acc.setCurrency("SGD");

        req.setAccounts(List.of(acc));

        // 3️⃣ Call Lambda handler locally
        AiSuggestionResponse resp = lambda.handleRequest(req, new MockContext());

        System.out.println(resp);
    }

    // 4️⃣ Mock AWS Lambda context
    static class MockContext implements Context {

        @Override
        public String getAwsRequestId() { return "req-1"; }

        @Override
        public String getLogGroupName() { return "local"; }

        @Override
        public String getLogStreamName() { return "local"; }

        @Override
        public String getFunctionName() { return "FinancialSuggestionLambda"; }

        @Override
        public String getFunctionVersion() { return "1"; }

        @Override
        public String getInvokedFunctionArn() { return "local"; }

        @Override
        public LambdaLogger getLogger() {
            return new LambdaLogger() {
                @Override
                public void log(String message) { System.out.println("[LOG] " + message); }
                @Override
                public void log(byte[] message) { System.out.println("[LOG-BYTES] " + new String(message)); }
            };
        }

        @Override
        public int getRemainingTimeInMillis() { return 30000; }

        @Override
        public int getMemoryLimitInMB() { return 512; }

        @Override
        public ClientContext getClientContext() { return null; }

        @Override
        public CognitoIdentity getIdentity() { return null; }
    }
}
