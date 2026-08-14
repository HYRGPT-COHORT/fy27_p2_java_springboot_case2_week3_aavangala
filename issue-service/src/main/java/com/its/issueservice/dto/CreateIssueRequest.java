package com.its.issueservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request payload for creating an issue; project ownership and assignee role are verified by the service.
 */
public class CreateIssueRequest {

    @Schema(description = "Short issue title", example = "Add dashboard filters", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Summary is required")
    private String summary;

    @Schema(description = "Project ID of the project containing this issue", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Project ID is required")
    @Positive(message = "Project ID must be positive")
    private Long project;

    @Schema(description = "Detailed issue description", example = "Filter issues by status", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Description is required")
    private String description;

    @Schema(description = "Issue priority", example = "HIGH", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Priority is required")
    private String priority;

    @Schema(description = "User ID of an existing ASSIGNEE", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Assignee ID is required")
    @Positive(message = "Assignee ID must be positive")
    private Long assignee;

    @Schema(description = "Current workflow status", example = "OPEN", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Status is required")
    private String status;

    @Schema(description = "Optional issue label", example = "dashboard")
    private String tag;

    @Schema(description = "Optional sprint name", example = "Sprint 1")
    private String sprint;

    @Schema(description = "Optional non-negative estimate", example = "3")
    @PositiveOrZero(message = "Story point cannot be negative")
    private Integer storyPoint;

    public CreateIssueRequest() {
    }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public Long getProject() { return project; }
    public void setProject(Long project) { this.project = project; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public Long getAssignee() { return assignee; }
    public void setAssignee(Long assignee) { this.assignee = assignee; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
    public String getSprint() { return sprint; }
    public void setSprint(String sprint) { this.sprint = sprint; }
    public Integer getStoryPoint() { return storyPoint; }
    public void setStoryPoint(Integer storyPoint) { this.storyPoint = storyPoint; }
}
