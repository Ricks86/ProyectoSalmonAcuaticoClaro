package com.aquacheck.backend.model;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entidad JPA para Alertas Hiperbáricas y Físicas.
 *
 * REGLA NORMATIVA DIRECTEMAR: Las alertas son estrictamente inborrables;
 * solo pueden ser revisadas y auditadas por el Jefe de Centro o Prevencionista.
 */
@Entity
@Table(name = "safety_alerts")
public class SafetyAlertEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long immersionPlanId;

    @Column(nullable = false)
    private String alertType; // EXCESO_VELOCIDAD_ASCENSO, EXCESO_VELOCIDAD_DESCENSO, BLOQUEO_SEMAFORO_ROJO

    @Column(nullable = false)
    private String severity = "CRITICA"; // CRITICA, ALTA, MODERADA

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(nullable = false)
    private Long createdAtTimestamp = System.currentTimeMillis();

    @Column(nullable = false)
    private String responsibleUser;

    @Column(nullable = false)
    private String reviewStatus = "PENDIENTE_REVISION"; // PENDIENTE_REVISION, REVISADA_POR_JEFE_CENTRO

    private String reviewedBy;

    private Long reviewedAtTimestamp;

    @Column(nullable = false)
    private String syncStatus = "SYNCED";

    @Column(nullable = false)
    private String operationUuid = UUID.randomUUID().toString();

    public SafetyAlertEntity() {}

    public SafetyAlertEntity(Long immersionPlanId, String alertType, String severity, String message, String responsibleUser) {
        this.immersionPlanId = immersionPlanId;
        this.alertType = alertType;
        this.severity = severity;
        this.message = message;
        this.responsibleUser = responsibleUser;
        this.createdAtTimestamp = System.currentTimeMillis();
        this.reviewStatus = "PENDIENTE_REVISION";
        this.syncStatus = "SYNCED";
        this.operationUuid = UUID.randomUUID().toString();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getImmersionPlanId() { return immersionPlanId; }
    public void setImmersionPlanId(Long immersionPlanId) { this.immersionPlanId = immersionPlanId; }

    public String getAlertType() { return alertType; }
    public void setAlertType(String alertType) { this.alertType = alertType; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Long getCreatedAtTimestamp() { return createdAtTimestamp; }
    public void setCreatedAtTimestamp(Long createdAtTimestamp) { this.createdAtTimestamp = createdAtTimestamp; }

    public String getResponsibleUser() { return responsibleUser; }
    public void setResponsibleUser(String responsibleUser) { this.responsibleUser = responsibleUser; }

    public String getReviewStatus() { return reviewStatus; }
    public void setReviewStatus(String reviewStatus) { this.reviewStatus = reviewStatus; }

    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }

    public Long getReviewedAtTimestamp() { return reviewedAtTimestamp; }
    public void setReviewedAtTimestamp(Long reviewedAtTimestamp) { this.reviewedAtTimestamp = reviewedAtTimestamp; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getOperationUuid() { return operationUuid; }
    public void setOperationUuid(String operationUuid) { this.operationUuid = operationUuid; }
}
