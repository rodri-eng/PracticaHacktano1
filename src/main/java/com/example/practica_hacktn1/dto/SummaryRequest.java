package com.example.practica_hacktn1.dto;

import java.time.LocalDate;

public record SummaryRequest(
        LocalDate from,
        LocalDate to,
        String branch,
        String emailTo
) {}