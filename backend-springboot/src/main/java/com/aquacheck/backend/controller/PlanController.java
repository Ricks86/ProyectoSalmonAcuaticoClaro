package com.aquacheck.backend.controller;

import com.aquacheck.backend.model.ImmersionPlanEntity;
import com.aquacheck.backend.repository.ImmersionPlanRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
@Tag(name = "3. Planes de Inmersión", description = "Planificación de faenas, control de zarpe de la Armada y asignación de personal.")
@CrossOrigin(origins = "*")
public class PlanController {

    private final ImmersionPlanRepository planRepository;

    public PlanController(ImmersionPlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @GetMapping
    @Operation(summary = "Listar faenas planificadas", description = "Retorna todos los planes o filtrados por estado (PLANIFICADA, EN_CURSO, FINALIZADA).")
    public ResponseEntity<List<ImmersionPlanEntity>> getPlans(@RequestParam(required = false) String status) {
        if (status != null && !status.trim().isEmpty()) {
            return ResponseEntity.ok(planRepository.findByStatus(status.toUpperCase()));
        }
        return ResponseEntity.ok(planRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar plan por ID")
    public ResponseEntity<ImmersionPlanEntity> getPlanById(@PathVariable Long id) {
        return ResponseEntity.ok(planRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan no encontrado")));
    }

    @PostMapping
    @Operation(summary = "Crear o sincronizar plan de inmersión", description = "Soporta idempotencia mediante el identificador universal operationUuid.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Plan creado exitosamente"),
            @ApiResponse(responseCode = "200", description = "Plan ya existente sincronizado (idempotente)")
    })
    public ResponseEntity<ImmersionPlanEntity> createPlan(@RequestBody ImmersionPlanEntity plan) {
        if (plan.getOperationUuid() != null) {
            var existing = planRepository.findByOperationUuid(plan.getOperationUuid());
            if (existing.isPresent()) {
                return ResponseEntity.ok(existing.get());
            }
        }
        plan.setSyncStatus("SYNCED");
        ImmersionPlanEntity saved = planRepository.save(plan);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar estado del plan", description = "Permite cambiar estado de faena (ej. iniciar descenso a EN_CURSO o finalizarla).")
    public ResponseEntity<ImmersionPlanEntity> updatePlan(@PathVariable Long id, @RequestBody ImmersionPlanEntity updated) {
        ImmersionPlanEntity plan = planRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan no encontrado"));

        plan.setStatus(updated.getStatus());
        plan.setLocation(updated.getLocation());
        plan.setAssignedEquipment(updated.getAssignedEquipment());
        plan.setWorkType(updated.getWorkType());
        plan.setDurationMinutes(updated.getDurationMinutes());
        plan.setNavyApproved(updated.isNavyApproved());
        plan.setDiverIds(updated.getDiverIds());
        plan.setStandbyDiverId(updated.getStandbyDiverId());

        return ResponseEntity.ok(planRepository.save(plan));
    }
}
