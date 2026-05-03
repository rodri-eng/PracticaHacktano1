package com.example.practica_hacktn1.dto;

public record SummaryResponse(
        String requestId,
        String status,
        String message,
        String estimatedTime,
        String requestedAt
) {}