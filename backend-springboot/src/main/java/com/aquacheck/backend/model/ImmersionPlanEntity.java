package com.aquacheck.backend.model;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entidad JPA que representa los planes de inmersión para faenas de cultivo acuícola.
 */
@Entity
@Table(name = "immersion_plans")
public class ImmersionPlanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String date;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String assignedEquipment;

    @Column(nullable = false)
    private String workType;

    @Column(nullable = false)
    private String immersionLevel = "INTERMEDIO";

    @Column(nullable = false)
    private boolean navyApproved = true;

    @Column(nullable = false)
    private int durationMinutes = 60;

    @Column(nullable = false, length = 1000)
    private String tableRecommendations = "Tablas DIRECTEMAR - Armada de Chile";

    private Integer templateId;

    @Column(nullable = false)
    private String status = "PLANIFICADA"; // PLANIFICADA, EN_CURSO, FINALIZADA

    private Long supervisorId;

    @Column(nullable = false)
    private String diverIds = "";

    private Long standbyDiverId;

    @Column(nullable = false)
    private String syncStatus = "SYNCED";

    @Column(nullable = false)
    private String operationUuid = UUID.randomUUID().toString();

    public ImmersionPlanEntity() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getAssignedEquipment() { return assignedEquipment; }
    public void setAssignedEquipment(String assignedEquipment) { this.assignedEquipment = assignedEquipment; }

    public String getWorkType() { return workType; }
    public void setWorkType(String workType) { this.workType = workType; }

    public String getImmersionLevel() { return immersionLevel; }
    public void setImmersionLevel(String immersionLevel) { this.immersionLevel = immersionLevel; }

    public boolean isNavyApproved() { return navyApproved; }
    public void setNavyApproved(boolean navyApproved) { this.navyApproved = navyApproved; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public String getTableRecommendations() { return tableRecommendations; }
    public void setTableRecommendations(String tableRecommendations) { this.tableRecommendations = tableRecommendations; }

    public Integer getTemplateId() { return templateId; }
    public void setTemplateId(Integer templateId) { this.templateId = templateId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Long getSupervisorId() { return supervisorId; }
    public void setSupervisorId(Long supervisorId) { this.supervisorId = supervisorId; }

    public String getDiverIds() { return diverIds; }
    public void setDiverIds(String diverIds) { this.diverIds = diverIds; }

    public Long getStandbyDiverId() { return standbyDiverId; }
    public void setStandbyDiverId(Long standbyDiverId) { this.standbyDiverId = standbyDiverId; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getOperationUuid() { return operationUuid; }
    public void setOperationUuid(String operationUuid) { this.operationUuid = operationUuid; }
}
