package com.its.projectservice.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.its.projectservice.client.IssueClient;
import com.its.projectservice.client.UserClient;
import com.its.projectservice.dto.IssueDto;
import com.its.projectservice.dto.ProjectRequest;
import com.its.projectservice.dto.ProjectResponse;
import com.its.projectservice.dto.UserDto;
import com.its.projectservice.entity.Project;
import com.its.projectservice.exception.ForbiddenException;
import com.its.projectservice.exception.ResourceNotFoundException;
import com.its.projectservice.exception.ValidationException;
import com.its.projectservice.repository.ProjectRepository;
import com.its.projectservice.service.ProjectService;

/**
 * Implements project CRUD operations and ensures only a project's owner can modify it.
 * Issue lookups are delegated to issue-service through OpenFeign.
 */
@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final IssueClient issueClient;
    private final UserClient userClient;

    public ProjectServiceImpl(ProjectRepository projectRepository, IssueClient issueClient, UserClient userClient) {
        this.projectRepository = projectRepository;
        this.issueClient = issueClient;
        this.userClient = userClient;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    /** Creates a project and derives its owner from the authenticated caller header. */
    public ProjectResponse createProject(Long callerUserId, ProjectRequest projectRequest) {
        requireProjectOwner(callerUserId);
        validateProject(projectRequest);
        Project project = toEntity(projectRequest);
        project.setId(null);
        project.setProjectOwner(callerUserId);
        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        return toResponse(project);
    }

    @Override
    /** Updates a project only when the caller is both a project owner and the recorded owner. */
    public ProjectResponse updateProject(Long callerUserId, Long id, ProjectRequest projectRequest) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        requireProjectOwner(callerUserId);
        requireOwnership(callerUserId, project);
        validateProject(projectRequest);
        project.setProjectName(projectRequest.getProjectName());
        project.setStartDate(projectRequest.getStartDate());
        project.setEndDate(projectRequest.getEndDate());
        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    /** Deletes a project only when the caller is its recorded project owner. */
    public void deleteProject(Long callerUserId, Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        requireProjectOwner(callerUserId);
        requireOwnership(callerUserId, project);
        if (!issueClient.getIssuesByProject(project.getId()).isEmpty()) {
            throw new ValidationException("Cannot delete a project that has issues");
        }
        projectRepository.delete(project);
    }

    @Override
    public List<ProjectResponse> getProjectsByOwner(Long ownerId) {
        return projectRepository.findByProjectOwner(ownerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<IssueDto> getIssuesByProjectId(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
        return issueClient.getIssuesByProject(project.getId());
    }

    @Override
    public List<IssueDto> getIssuesByProjectName(String name) {
        Project project = projectRepository.findByProjectName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with name: " + name));
        return issueClient.getIssuesByProject(project.getId());
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(project.getId(), project.getProjectName(), project.getStartDate(),
                project.getEndDate(), project.getProjectOwner());
    }

    private Project toEntity(ProjectRequest request) {
        return new Project(null, request.getProjectName(), request.getStartDate(),
                request.getEndDate(), null);
    }

    private void requireProjectOwner(Long callerUserId) {
        UserDto caller = userClient.getUserById(callerUserId);
        if (!"PROJECT_OWNER".equals(caller.getRole())) {
            throw new ForbiddenException("Only a PROJECT_OWNER can manage projects");
        }
    }

    private void requireOwnership(Long callerUserId, Project project) {
        // A PROJECT_OWNER role does not grant access to projects owned by other users.
        if (!callerUserId.equals(project.getProjectOwner())) {
            throw new ForbiddenException("Only the project owner can modify this project");
        }
    }

    private void validateProject(ProjectRequest projectRequest) {
        if (projectRequest.getProjectName() == null || projectRequest.getProjectName().isBlank()
                || projectRequest.getStartDate() == null || projectRequest.getEndDate() == null) {
            throw new ValidationException("Project name, start date, and end date are required");
        }
        if (projectRequest.getEndDate().isBefore(projectRequest.getStartDate())) {
            throw new ValidationException("End date cannot be before start date");
        }
    }
}
