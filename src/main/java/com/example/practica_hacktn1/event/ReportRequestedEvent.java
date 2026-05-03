package com.example.practica_hacktn1.event;

import java.time.LocalDate;

public record ReportRequestedEvent(
        LocalDate from,
        LocalDate to,
        String branch,
        String emailTo
) {}