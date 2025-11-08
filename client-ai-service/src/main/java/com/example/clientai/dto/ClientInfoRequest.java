package com.example.clientai.dto;

import lombok.Data;

@Data
public class ClientInfoRequest {
    private double totalSavings;
    private int yearsToGrow;
    private double currentInterestRate;
    private String clientProfile;  // e.g. 'retail', 'premium', etc.
    // add other fields you want agents to send to simulate client info
}
