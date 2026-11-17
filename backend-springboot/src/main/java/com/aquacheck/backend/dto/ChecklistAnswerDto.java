package com.aquacheck.backend.dto;

import java.util.UUID;

public class ChecklistAnswerDto {
    private Long templateItemId;
    private String status; // APROBADO, RECHAZADO, OBSERVACION
    private String equipmentType = "NONE";
    private Long capturedAtTimestamp = 0L;
    private String responsibleUserName = "";
    private String mockImageUri;
    private String operationUuid = UUID.randomUUID().toString();

    public ChecklistAnswerDto() {}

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

    public String getOperationUuid() { return operationUuid; }
    public void setOperationUuid(String operationUuid) { this.operationUuid = operationUuid; }
}
