package com.its.projectservice.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request payload for project creation and update; the owner is always derived from the caller.
 */
public class ProjectRequest {

    @Schema(description = "Project name", example = "Issue Tracking System", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Project name is required")
    private String projectName;

    @Schema(description = "Project start date", example = "2026-08-13", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @Schema(description = "Project end date; it cannot be before startDate", example = "2026-10-01", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "End date is required")
    private LocalDate endDate;

    public ProjectRequest() {
    }

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
