package com.its.issueservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request payload for editable issue fields; project and assignee remain immutable after creation.
 */
public class UpdateIssueRequest {

    @Schema(description = "Short issue title", example = "Add dashboard filters", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Summary is required")
    private String summary;

    @Schema(description = "Detailed issue description", example = "Filter issues by status", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Description is required")
    private String description;

    @Schema(description = "Issue priority", example = "HIGH", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Priority is required")
    private String priority;

    @Schema(description = "Current workflow status", example = "IN_PROGRESS", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Status is required")
    private String status;

    @Schema(description = "Optional issue label", example = "dashboard")
    private String tag;

    @Schema(description = "Optional sprint name", example = "Sprint 1")
    private String sprint;

    @Schema(description = "Optional non-negative estimate", example = "3")
    @PositiveOrZero(message = "Story point cannot be negative")
    private Integer storyPoint;

    public UpdateIssueRequest() {
    }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public String getSprint() { return sprint; }
    public void setSprint(String sprint) { this.sprint = sprint; }
    public Integer getStoryPoint() { return storyPoint; }
    public void setStoryPoint(Integer storyPoint) { this.storyPoint = storyPoint; }
}
