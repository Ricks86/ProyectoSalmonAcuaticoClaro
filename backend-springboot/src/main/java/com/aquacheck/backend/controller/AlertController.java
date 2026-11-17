package com.aquacheck.backend.controller;

import com.aquacheck.backend.dto.ReviewAlertRequest;
import com.aquacheck.backend.model.SafetyAlertEntity;
import com.aquacheck.backend.repository.SafetyAlertRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
@Tag(name = "6. Alertas Hiperbáricas y Auditoría (Inborrables)", description = "Gestión de eventos críticos, violaciones de velocidad y auditoría de seguridad para el Jefe de Centro. Las alertas son estrictamente inborrables.")
@CrossOrigin(origins = "*")
public class AlertController {

    private final SafetyAlertRepository alertRepository;

    public AlertController(SafetyAlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    @GetMapping
    @Operation(summary = "Listar alertas de seguridad", description = "Retorna todas las alertas o filtradas por estado de revisión (PENDIENTE_REVISION, REVISADA_POR_JEFE_CENTRO).")
    public ResponseEntity<List<SafetyAlertEntity>> getAlerts(@RequestParam(required = false) String status) {
        if (status != null && !status.trim().isEmpty()) {
            return ResponseEntity.ok(alertRepository.findByReviewStatus(status.toUpperCase()));
        }
        return ResponseEntity.ok(alertRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar alerta por ID")
    public ResponseEntity<SafetyAlertEntity> getAlertById(@PathVariable Long id) {
        return ResponseEntity.ok(alertRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alerta no encontrada")));
    }

    @PutMapping("/{id}/review")
    @Operation(
            summary = "Auditar y revisar alerta hiperbárica",
            description = "Permite al Jefe de Centro o Prevencionista consignar su revisión formal de una infracción. " +
                    "La alerta no se elimina para conservar la cadena de custodia y trazabilidad forense."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Alerta auditada y marcada como revisada"),
            @ApiResponse(responseCode = "404", description = "Alerta no encontrada")
    })
    public ResponseEntity<SafetyAlertEntity> reviewAlert(
            @PathVariable Long id,
            @Valid @RequestBody ReviewAlertRequest reviewRequest) {
        SafetyAlertEntity alert = alertRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alerta no encontrada"));

        alert.setReviewStatus(reviewRequest.getReviewStatus());
        alert.setReviewedBy(reviewRequest.getReviewedBy());
        alert.setReviewedAtTimestamp(System.currentTimeMillis());

        return ResponseEntity.ok(alertRepository.save(alert));
    }
}
