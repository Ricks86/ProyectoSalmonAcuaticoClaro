package com.aquacheck.backend.dto;

import java.util.List;
import java.util.UUID;

public class ChecklistSyncRequest {
    private Long recordId;
    private Long immersionPlanId;
    private Long diverId;
    private Long supervisorId;
    private String type = "PRE";
    private Long timestamp = System.currentTimeMillis();
    private List<ChecklistAnswerDto> answers;
    private String operationUuid = UUID.randomUUID().toString();

    public ChecklistSyncRequest() {}

    public Long getRecordId() { return recordId; }
    public void setRecordId(Long recordId) { this.recordId = recordId; }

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

    public List<ChecklistAnswerDto> getAnswers() { return answers; }
    public void setAnswers(List<ChecklistAnswerDto> answers) { this.answers = answers; }

    public String getOperationUuid() { return operationUuid; }
    public void setOperationUuid(String operationUuid) { this.operationUuid = operationUuid; }
}
