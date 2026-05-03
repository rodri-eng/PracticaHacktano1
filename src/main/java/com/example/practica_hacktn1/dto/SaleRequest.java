package com.example.practica_hacktn1.dto;

import java.time.LocalDateTime;

public record SaleRequest(
        String sku,
        Integer units,
        Double price,
        String branch,
        LocalDateTime soldAt
) {}
