package com.its.issueservice.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** JPA entity representing an issue stored by issue-service; project and assignee are external user-service IDs. */
@Entity
@Table(name = "issue")
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String summary;

    private Long project;

    private String description;

    private String priority;

    private Long assignee;

    private String status;

    private LocalDateTime createdOn;

    private LocalDateTime lastUpdated;

    private String tag;

    private String sprint;

    private Integer storyPoint;

    public Issue() {
    }

    public Issue(Long id, String summary, Long project, String description, String priority,
                 Long assignee, String status, LocalDateTime createdOn, LocalDateTime lastUpdated,
                 String tag, String sprint, Integer storyPoint) {
        this.id = id;
        this.summary = summary;
        this.project = project;
        this.description = description;
        this.priority = priority;
        this.assignee = assignee;
        this.status = status;
        this.createdOn = createdOn;
        this.lastUpdated = lastUpdated;
        this.tag = tag;
        this.sprint = sprint;
        this.storyPoint = storyPoint;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public Long getProject() {
        return project;
    }

    public void setProject(Long project) {
        this.project = project;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Long getAssignee() {
        return assignee;
    }

    public void setAssignee(Long assignee) {
        this.assignee = assignee;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(LocalDateTime createdOn) {
        this.createdOn = createdOn;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getSprint() {
        return sprint;
    }

    public void setSprint(String sprint) {
        this.sprint = sprint;
    }

    public Integer getStoryPoint() {
        return storyPoint;
    }

    public void setStoryPoint(Integer storyPoint) {
        this.storyPoint = storyPoint;
    }

    @Override
    public String toString() {
        return "Issue{" +
                "id=" + id +
                ", summary='" + summary + '\'' +
                ", project=" + project +
                ", priority='" + priority + '\'' +
                ", assignee=" + assignee +
                ", status='" + status + '\'' +
                ", sprint='" + sprint + '\'' +
                ", storyPoint=" + storyPoint +
                '}';
    }
}
