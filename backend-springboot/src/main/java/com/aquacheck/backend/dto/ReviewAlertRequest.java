package com.aquacheck.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class ReviewAlertRequest {
    @NotBlank(message = "El nombre del revisor es obligatorio")
    private String reviewedBy;

    private String reviewStatus = "REVISADA_POR_JEFE_CENTRO";

    public ReviewAlertRequest() {}
    public ReviewAlertRequest(String reviewedBy, String reviewStatus) {
        this.reviewedBy = reviewedBy;
        this.reviewStatus = reviewStatus;
    }

    public String getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(String reviewedBy) { this.reviewedBy = reviewedBy; }

    public String getReviewStatus() { return reviewStatus; }
    public void setReviewStatus(String reviewStatus) { this.reviewStatus = reviewStatus; }
}
