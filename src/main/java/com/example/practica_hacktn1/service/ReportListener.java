package com.example.practica_hacktn1.service;

import com.example.practica_hacktn1.event.ReportRequestedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ReportListener {

    private final GitHubModelsClient aiClient;
    private final EmailService emailService;

    public ReportListener(GitHubModelsClient aiClient, EmailService emailService) {
        this.aiClient = aiClient;
        this.emailService = emailService;
    }

    @Async
    @EventListener
    public void handleReportRequest(ReportRequestedEvent event) {
        try {
            // 1. Datos simulados (tu compañero "El Persistente" conectará esto a la BD después)
            int totalUnits = 1500;
            double totalRevenue = 3500.00;
            String topSku = "OREO_CLASSIC_12";
            String topBranch = event.branch() != null ? event.branch() : "Global";

            // 2. Pedir resumen a GitHub Models
            String summary = aiClient.generateSummary(totalUnits, totalRevenue, topSku, topBranch);

            // 3. Enviar por correo
            String subject = "Reporte Semanal Oreo - " + event.from() + " a " + event.to();
            emailService.sendSummaryEmail(event.emailTo(), subject, summary);

            System.out.println("✅ Reporte enviado exitosamente a: " + event.emailTo());

        } catch (Exception e) {
            System.err.println("❌ Error al procesar el reporte asíncrono: " + e.getMessage());
        }
    }
}