package com.aquacheck.backend.model;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entidad JPA para la respuesta individual de un ítem de checklist evaluado en terreno.
 */
@Entity
@Table(name = "checklist_answers")
public class ChecklistAnswerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long recordId;

    @Column(nullable = false)
    private Long templateItemId;

    @Column(nullable = false)
    private String status; // APROBADO, RECHAZADO, OBSERVACION

    private String equipmentType = "NONE";
    private Long capturedAtTimestamp = 0L;
    private String responsibleUserName = "";
    private String mockImageUri;

    @Column(nullable = false)
    private String syncStatus = "SYNCED";

    @Column(nullable = false)
    private String operationUuid = UUID.randomUUID().toString();

    public ChecklistAnswerEntity() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }

    public Long getTemplateItemId() { return templateItemId; }
    public void setTemplateItemId(Long templateItemId) { this.templateItemId = templateItemId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getEquipmentType() { return equipmentType; }
    public void setEquipmentType(String equipmentType) { this.equipmentType = equipmentType; }

    public Long getCapturedAtTimestamp() { return capturedAtTimestamp; }
    public void setCapturedAtTimestamp(Long capturedAtTimestamp) { this.capturedAtTimestamp = capturedAtTimestamp; }

    public String getResponsibleUserName() { return responsibleUserName; }
    public void setResponsibleUserName(String responsibleUserName) { this.responsibleUserName = responsibleUserName; }

    public String getMockImageUri() { return mockImageUri; }
    public void setMockImageUri(String mockImageUri) { this.mockImageUri = mockImageUri; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getOperationUuid() { return operationUuid; }
    public void setOperationUuid(String operationUuid) { this.operationUuid = operationUuid; }
}
