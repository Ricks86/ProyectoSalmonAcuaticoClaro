package com.aquacheck.backend.model;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entidad JPA para la Bitácora Oficial Post-Inmersión y telemetría hiperbárica.
 */
@Entity
@Table(name = "post_dive_logs")
public class PostDiveLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long immersionPlanId;

    @Column(nullable = false)
    private Long diverId;

    @Column(nullable = false)
    private String diverName;

    @Column(nullable = false)
    private String recordedBySupervisor;

    @Column(nullable = false)
    private Long timestamp;

    @Column(nullable = false)
    private Double maxDepthMeters;

    @Column(nullable = false)
    private Integer bottomTimeMinutes;

    @Column(nullable = false)
    private Double maxDescentSpeedMMin;

    @Column(nullable = false)
    private Double maxAscentSpeedMMin;

    @Column(nullable = false)
    private String dataSource = "DISPOSITIVO_CENSUS";

    private String observations = "";

    @Column(nullable = false)
    private Boolean hasSpeedViolation = false;

    @Column(nullable = false)
    private String syncStatus = "SYNCED";

    @Column(nullable = false)
    private String operationUuid = UUID.randomUUID().toString();

    public PostDiveLogEntity() {}

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getImmersionPlanId() { return immersionPlanId; }
    public void setImmersionPlanId(Long immersionPlanId) { this.immersionPlanId = immersionPlanId; }

    public Long getDiverId() { return diverId; }
    public void setDiverId(Long diverId) { this.diverId = diverId; }

    public String getDiverName() { return diverName; }
    public void setDiverName(String diverName) { this.diverName = diverName; }

    public String getRecordedBySupervisor() { return recordedBySupervisor; }
    public void setRecordedBySupervisor(String recordedBySupervisor) { this.recordedBySupervisor = recordedBySupervisor; }

    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }

    public Double getMaxDepthMeters() { return maxDepthMeters; }
    public void setMaxDepthMeters(Double maxDepthMeters) { this.maxDepthMeters = maxDepthMeters; }

    public Integer getBottomTimeMinutes() { return bottomTimeMinutes; }
    public void setBottomTimeMinutes(Integer bottomTimeMinutes) { this.bottomTimeMinutes = bottomTimeMinutes; }

    public Double getMaxDescentSpeedMMin() { return maxDescentSpeedMMin; }
    public void setMaxDescentSpeedMMin(Double maxDescentSpeedMMin) { this.maxDescentSpeedMMin = maxDescentSpeedMMin; }

    public Double getMaxAscentSpeedMMin() { return maxAscentSpeedMMin; }
    public void setMaxAscentSpeedMMin(Double maxAscentSpeedMMin) { this.maxAscentSpeedMMin = maxAscentSpeedMMin; }

    public String getDataSource() { return dataSource; }
    public void setDataSource(String dataSource) { this.dataSource = dataSource; }

    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }

    public Boolean getHasSpeedViolation() { return hasSpeedViolation; }
    public void setHasSpeedViolation(Boolean hasSpeedViolation) { this.hasSpeedViolation = hasSpeedViolation; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getOperationUuid() { return operationUuid; }
    public void setOperationUuid(String operationUuid) { this.operationUuid = operationUuid; }
}
