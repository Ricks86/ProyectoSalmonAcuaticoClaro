package com.aquacheck.backend.model;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entidad JPA para el registro y certificación de un checklist de seguridad pre o post inmersión.
 */
@Entity
@Table(name = "checklist_records")
public class ChecklistRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long immersionPlanId;

    @Column(nullable = false)
    private Long diverId;

    @Column(nullable = false)
    private Long supervisorId;

    @Column(nullable = false)
    private String type; // PRE, POST

    @Column(nullable = false)
    private Long timestamp;

    private String supervisorSignature = "";
    private String diverSignature = "";
    private boolean responsibilityAccepted = true;

    @Column(nullable = false)
    private String trafficLightStatus = "VERDE"; // VERDE, AMARILLO, ROJO

    @Column(nullable = false)
    private String syncStatus = "SYNCED";

    @Column(nullable = false)
    private String operationUuid = UUID.randomUUID().toString();

    public ChecklistRecordEntity() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getImmersionPlanId() { return immersionPlanId; }
    public void setImmersionPlanId(Long immersionPlanId) { this.immersionPlanId = immersionPlanId; }

    public Long getDiverId() { return diverId; }
    public void setDiverId(Long diverId) { this.diverId = diverId; }

    public Long getSupervisorId() { return supervisorId; }
    public void setSupervisorId(Long supervisorId) { this.supervisorId = supervisorId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }

    public String getSupervisorSignature() { return supervisorSignature; }
    public void setSupervisorSignature(String supervisorSignature) { this.supervisorSignature = supervisorSignature; }

    public String getDiverSignature() { return diverSignature; }
    public void setDiverSignature(String diverSignature) { this.diverSignature = diverSignature; }

    public boolean isResponsibilityAccepted() { return responsibilityAccepted; }
    public void setResponsibilityAccepted(boolean responsibilityAccepted) { this.responsibilityAccepted = responsibilityAccepted; }

    public String getTrafficLightStatus() { return trafficLightStatus; }
    public void setTrafficLightStatus(String trafficLightStatus) { this.trafficLightStatus = trafficLightStatus; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getOperationUuid() { return operationUuid; }
    public void setOperationUuid(String operationUuid) { this.operationUuid = operationUuid; }
}
