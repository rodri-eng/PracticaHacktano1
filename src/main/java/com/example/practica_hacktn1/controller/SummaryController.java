package com.example.practica_hacktn1.controller;

import com.example.practica_hacktn1.dto.SummaryRequest;
import com.example.practica_hacktn1.dto.SummaryResponse;
import com.example.practica_hacktn1.event.ReportRequestedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/sales")
public class SummaryController {

    private final ApplicationEventPublisher eventPublisher;

    public SummaryController(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @PostMapping("/summary/weekly")
    public ResponseEntity<SummaryResponse> requestWeeklySummary(
            @RequestBody SummaryRequest request,
            Principal principal) {

        // 1. Generar un ID único para la petición
        String requestId = "req_" + UUID.randomUUID().toString().substring(0, 8);

        // 2. Obtener el usuario que hace la petición (si existe el token JWT)
        String requestedBy = (principal != null) ? principal.getName() : "usuario_desconocido";

        // 3. Crear el evento con los nuevos datos que te pidieron
        ReportRequestedEvent event = new ReportRequestedEvent(
                requestId,
                request.from(),
                request.to(),
                request.branch(),
                request.emailTo(),
                requestedBy
        );

        // 4. ¡Publicar el evento! Esto despierta a tu ReportListener en segundo plano
        eventPublisher.publishEvent(event);

        // 5. Armar la respuesta inmediata
        SummaryResponse response = new SummaryResponse(
                requestId,
                "PROCESSING",
                "Su solicitud de reporte está siendo procesada. Recibirá el resumen en " + request.emailTo() + " en unos momentos.",
                "30-60 segundos",
                Instant.now().toString()
        );

        // 6. Retornar 202 Accepted inmediatamente
        return ResponseEntity.accepted().body(response);
    }
}