package com.its.issueservice.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.its.issueservice.client.ProjectClient;
import com.its.issueservice.client.UserClient;
import com.its.issueservice.dto.CreateIssueRequest;
import com.its.issueservice.dto.IssueResponse;
import com.its.issueservice.dto.ProjectDto;
import com.its.issueservice.dto.UpdateIssueRequest;
import com.its.issueservice.dto.UserDto;
import com.its.issueservice.entity.Issue;
import com.its.issueservice.exception.ForbiddenException;
import com.its.issueservice.exception.ResourceNotFoundException;
import com.its.issueservice.exception.ValidationException;
import com.its.issueservice.repository.IssueRepository;
import com.its.issueservice.service.IssueService;

/**
 * Implements issue lifecycle operations and enforces the project's role-based ownership rules.
 * Project owners create issues for their own projects; assigned users update or delete their issues.
 */
@Service
public class IssueServiceImpl implements IssueService {

    private final IssueRepository issueRepository;
    private final ProjectClient projectClient;
    private final UserClient userClient;

    public IssueServiceImpl(IssueRepository issueRepository, ProjectClient projectClient, UserClient userClient) {
        this.issueRepository = issueRepository;
        this.projectClient = projectClient;
        this.userClient = userClient;
    }

    @Override
    public List<IssueResponse> getAllIssues() {
        return issueRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    /**
     * Creates an issue only after confirming that the caller owns the project and the assignee has
     * the ASSIGNEE role. Timestamps are server-controlled to prevent client-side tampering.
     */
    public IssueResponse createIssue(Long callerUserId, CreateIssueRequest createIssueRequest) {
        validateIssueCreation(createIssueRequest);
        requireProjectOwnership(callerUserId, createIssueRequest.getProject());
        requireAssignee(createIssueRequest.getAssignee());
        Issue issue = toEntity(createIssueRequest);
        issue.setId(null);
        LocalDateTime now = LocalDateTime.now();
        issue.setCreatedOn(now);
        issue.setLastUpdated(now);
        Issue saved = issueRepository.save(issue);
        return toResponse(saved);
    }

    @Override
    public IssueResponse getIssueById(Long id) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found with id: " + id));
        return toResponse(issue);
    }

    @Override
    /** Updates mutable issue details while preserving its project and original assignee. */
    public IssueResponse updateIssue(Long callerUserId, Long id, UpdateIssueRequest updateIssueRequest) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found with id: " + id));
        requireAssignedAssignee(callerUserId, issue);
        validateIssueUpdate(updateIssueRequest);
        issue.setSummary(updateIssueRequest.getSummary());
        issue.setDescription(updateIssueRequest.getDescription());
        issue.setPriority(updateIssueRequest.getPriority());
        issue.setStatus(updateIssueRequest.getStatus());
        issue.setTag(updateIssueRequest.getTag());
        issue.setSprint(updateIssueRequest.getSprint());
        issue.setStoryPoint(updateIssueRequest.getStoryPoint());
        issue.setLastUpdated(LocalDateTime.now());
        Issue saved = issueRepository.save(issue);
        return toResponse(saved);
    }

    @Override
    /** Deletes an issue only when the caller is the user currently assigned to it. */
    public void deleteIssue(Long callerUserId, Long id) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found with id: " + id));
        requireAssignedAssignee(callerUserId, issue);
        issueRepository.delete(issue);
    }

    @Override
    public List<IssueResponse> getIssuesByProject(Long projectId) {
        return issueRepository.findByProject(projectId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    /** Resolves an owner's projects remotely, then queries all issues in those projects locally. */
    public List<IssueResponse> getIssuesByOwner(Long ownerId) {
        List<ProjectDto> projects = projectClient.getProjectsByOwner(ownerId);
        List<Long> projectIds = projects.stream()
                .map(ProjectDto::getId)
                .collect(Collectors.toList());
        if (projectIds.isEmpty()) {
            return List.of();
        }
        return issueRepository.findByProjectIn(projectIds).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<IssueResponse> getIssuesByAssignee(Long assigneeId) {
        return issueRepository.findByAssignee(assigneeId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private IssueResponse toResponse(Issue issue) {
        return new IssueResponse(issue.getId(), issue.getSummary(), issue.getProject(),
                issue.getDescription(), issue.getPriority(), issue.getAssignee(),
                issue.getStatus(), issue.getCreatedOn(), issue.getLastUpdated(),
                issue.getTag(), issue.getSprint(), issue.getStoryPoint());
    }

    private Issue toEntity(CreateIssueRequest request) {
        return new Issue(null, request.getSummary(), request.getProject(),
                request.getDescription(), request.getPriority(), request.getAssignee(),
                request.getStatus(), null, null, request.getTag(), request.getSprint(), request.getStoryPoint());
    }

    private void requireProjectOwnership(Long callerUserId, Long projectId) {
        // Role membership alone is insufficient: the caller must own this specific project.
        UserDto caller = userClient.getUserById(callerUserId);
        if (!"PROJECT_OWNER".equals(caller.getRole())) {
            throw new ForbiddenException("Only a PROJECT_OWNER can create issues");
        }
        ProjectDto project = projectClient.getProjectById(projectId);
        if (!callerUserId.equals(project.getProjectOwner())) {
            throw new ForbiddenException("Only the project owner can create issues for this project");
        }
    }

    private void requireAssignee(Long assigneeId) {
        UserDto assignee = userClient.getUserById(assigneeId);
        if (!"ASSIGNEE".equals(assignee.getRole())) {
            throw new ValidationException("Issue assignee must have the ASSIGNEE role");
        }
    }

    private void requireAssignedAssignee(Long callerUserId, Issue issue) {
        // Both role and resource ownership are required for a write operation.
        UserDto caller = userClient.getUserById(callerUserId);
        if (!"ASSIGNEE".equals(caller.getRole()) || !callerUserId.equals(issue.getAssignee())) {
            throw new ForbiddenException("Only the assigned ASSIGNEE can modify this issue");
        }
    }

    private void validateIssueCreation(CreateIssueRequest request) {
        if (request.getSummary() == null || request.getSummary().isBlank()
                || request.getProject() == null
                || request.getDescription() == null || request.getDescription().isBlank()
                || request.getPriority() == null || request.getPriority().isBlank()
                || request.getAssignee() == null
                || request.getStatus() == null || request.getStatus().isBlank()) {
            throw new ValidationException("Summary, project, description, priority, assignee, and status are required");
        }
        if (request.getStoryPoint() != null && request.getStoryPoint() < 0) {
            throw new ValidationException("Story point cannot be negative");
        }
    }

    private void validateIssueUpdate(UpdateIssueRequest request) {
        if (request.getSummary() == null || request.getSummary().isBlank()
                || request.getDescription() == null || request.getDescription().isBlank()
                || request.getPriority() == null || request.getPriority().isBlank()
                || request.getStatus() == null || request.getStatus().isBlank()) {
            throw new ValidationException("Summary, description, priority, and status are required");
        }
        if (request.getStoryPoint() != null && request.getStoryPoint() < 0) {
            throw new ValidationException("Story point cannot be negative");
        }
    }
}
