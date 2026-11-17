package com.aquacheck.backend.controller;

import com.aquacheck.backend.model.PostDiveLogEntity;
import com.aquacheck.backend.repository.PostDiveLogRepository;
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
@RequestMapping("/api/post-dive-logs")
@Tag(name = "5. Bitácoras Post-Inmersión y Telemetría Census", description = "Recepción de telemetría hiperbárica, validación de velocidades de descenso/ascenso (24/9 m/min) y detección de EDC.")
@CrossOrigin(origins = "*")
public class PostDiveLogController {

    private final PostDiveLogRepository postDiveLogRepository;
    private final SafetyValidationService safetyValidationService;

    public PostDiveLogController(PostDiveLogRepository postDiveLogRepository, SafetyValidationService safetyValidationService) {
        this.postDiveLogRepository = postDiveLogRepository;
        this.safetyValidationService = safetyValidationService;
    }

    @GetMapping
    @Operation(summary = "Consultar bitácoras registradas", description = "Retorna el historial telemétrico de faenas concluidas.")
    public ResponseEntity<List<PostDiveLogEntity>> getAllLogs(@RequestParam(required = false) Long planId) {
        if (planId != null) {
            return ResponseEntity.ok(postDiveLogRepository.findByImmersionPlanId(planId));
        }
        return ResponseEntity.ok(postDiveLogRepository.findAll());
    }

    @PostMapping
    @Operation(
            summary = "Registrar Bitácora y Validar Velocidades de Descompresión",
            description = "Valida automáticamente si el descenso superó 24 m/min o el ascenso superó 9 m/min. " +
                    "En caso de infracción, genera de inmediato una alerta crítica inborrable para el Jefe de Centro."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Bitácora registrada con éxito (Parámetros conformes)"),
            @ApiResponse(responseCode = "200", description = "Bitácora ya registrada previamente (Idempotencia)")
    })
    public ResponseEntity<PostDiveLogEntity> createPostDiveLog(@RequestBody PostDiveLogEntity log) {
        PostDiveLogEntity saved = safetyValidationService.validateAndSavePostDiveLog(log);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
