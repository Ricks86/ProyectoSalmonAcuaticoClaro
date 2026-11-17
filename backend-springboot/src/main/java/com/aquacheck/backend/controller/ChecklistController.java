package com.aquacheck.backend.controller;

import com.aquacheck.backend.dto.ChecklistSyncRequest;
import com.aquacheck.backend.dto.ChecklistSyncResponse;
import com.aquacheck.backend.model.ChecklistRecordEntity;
import com.aquacheck.backend.repository.ChecklistRecordRepository;
import com.aquacheck.backend.service.SafetyValidationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/checklists")
@Tag(name = "4. Checklists Digitales y Semáforo de Seguridad", description = "Validación obligatoria en servidor de listas de chequeo pre y post inmersión según normas DIRECTEMAR.")
@CrossOrigin(origins = "*")
public class ChecklistController {

    private final SafetyValidationService safetyValidationService;
    private final ChecklistRecordRepository checklistRecordRepository;

    public ChecklistController(SafetyValidationService safetyValidationService, ChecklistRecordRepository checklistRecordRepository) {
        this.safetyValidationService = safetyValidationService;
        this.checklistRecordRepository = checklistRecordRepository;
    }

    @GetMapping
    @Operation(summary = "Listar registros de checklist")
    public ResponseEntity<List<ChecklistRecordEntity>> getAllChecklistRecords(@RequestParam(required = false) Long planId) {
        if (planId != null) {
            return ResponseEntity.ok(checklistRecordRepository.findByImmersionPlanId(planId));
        }
        return ResponseEntity.ok(checklistRecordRepository.findAll());
    }

    @PostMapping
    @Operation(
            summary = "Certificar y Sincronizar Checklist Pre/Post Inmersión",
            description = "Aplica validaciones bloqueantes en servidor: si el buzo es mayor de 45 años sin test de esfuerzo, " +
                    "o si algún equipo crítico (Compresor, Buzo de Emergencia, Maleta de aire, Filtros, Aletas, Census) " +
                    "está en 'RECHAZADO' o sin fotografía obligatoria, el servidor rechaza con HTTP 422 y genera una alerta inborrable."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Checklist validado y aprobado en servidor (Semáforo Verde)"),
            @ApiResponse(responseCode = "422", description = "BLOQUEO DIRECTEMAR EN SERVIDOR: Infracción a normas críticas de seguridad"),
            @ApiResponse(responseCode = "400", description = "Datos de petición inválidos")
    })
    public ResponseEntity<ChecklistSyncResponse> syncChecklist(@RequestBody ChecklistSyncRequest request) {
        ChecklistSyncResponse response = safetyValidationService.validateAndSaveChecklist(request);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
