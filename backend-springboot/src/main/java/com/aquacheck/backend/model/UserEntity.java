package com.aquacheck.backend.model;

import jakarta.persistence.*;
import java.util.UUID;

/**
 * Entidad JPA que representa al personal de buceo y supervisión en AquaChile.
 */
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String role; // BUZO, SUPERVISOR, JEFE_CENTRO, PREVENCIONISTA, RECURSOS_HUMANOS

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String rut;

    @Column(nullable = false)
    private int age = 30;

    @Column(nullable = false)
    private boolean effortTestValid = true;

    @Column(nullable = false)
    private boolean medicalExamValid = true;

    @Column(nullable = false)
    private String diverLevel = "INTERMEDIO";

    @Column(nullable = false)
    private int totalDives = 0;

    @Column(nullable = false)
    private boolean supervisorLicenseValid = true;

    @Column(nullable = false)
    private String syncStatus = "SYNCED";

    @Column(nullable = false)
    private String operationUuid = UUID.randomUUID().toString();

    public UserEntity() {}

    public UserEntity(String name, String role, String email, String password, String rut, int age,
                      boolean effortTestValid, boolean medicalExamValid, String diverLevel,
                      int totalDives, boolean supervisorLicenseValid) {
        this.name = name;
        this.role = role;
        this.email = email;
        this.password = password;
        this.rut = rut;
        this.age = age;
        this.effortTestValid = effortTestValid;
        this.medicalExamValid = medicalExamValid;
        this.diverLevel = diverLevel;
        this.totalDives = totalDives;
        this.supervisorLicenseValid = supervisorLicenseValid;
        this.syncStatus = "SYNCED";
        this.operationUuid = UUID.randomUUID().toString();
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public boolean isEffortTestValid() { return effortTestValid; }
    public void setEffortTestValid(boolean effortTestValid) { this.effortTestValid = effortTestValid; }

    public boolean isMedicalExamValid() { return medicalExamValid; }
    public void setMedicalExamValid(boolean medicalExamValid) { this.medicalExamValid = medicalExamValid; }

    public String getDiverLevel() { return diverLevel; }
    public void setDiverLevel(String diverLevel) { this.diverLevel = diverLevel; }

    public int getTotalDives() { return totalDives; }
    public void setTotalDives(int totalDives) { this.totalDives = totalDives; }

    public boolean isSupervisorLicenseValid() { return supervisorLicenseValid; }
    public void setSupervisorLicenseValid(boolean supervisorLicenseValid) { this.supervisorLicenseValid = supervisorLicenseValid; }

    public String getSyncStatus() { return syncStatus; }
    public void setSyncStatus(String syncStatus) { this.syncStatus = syncStatus; }

    public String getOperationUuid() { return operationUuid; }
    public void setOperationUuid(String operationUuid) { this.operationUuid = operationUuid; }
}
