package com.aquacheck.backend.dto;

public class ChecklistSyncResponse {
    private boolean success;
    private String trafficLightStatus; // VERDE, AMARILLO, ROJO
    private String message;
    private Long recordId;
    private String operationUuid;

    public ChecklistSyncResponse() {}

    public ChecklistSyncResponse(boolean success, String trafficLightStatus, String message, Long recordId, String operationUuid) {
        this.success = success;
        this.trafficLightStatus = trafficLightStatus;
        this.message = message;
        this.recordId = recordId;
        this.operationUuid = operationUuid;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getTrafficLightStatus() { return trafficLightStatus; }
    public void setTrafficLightStatus(String trafficLightStatus) { this.trafficLightStatus = trafficLightStatus; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }

    public String getOperationUuid() { return operationUuid; }
    public void setOperationUuid(String operationUuid) { this.operationUuid = operationUuid; }
}
