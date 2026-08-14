package com.its.projectservice.service;

import java.util.List;

import com.its.projectservice.dto.IssueDto;
import com.its.projectservice.dto.ProjectRequest;
import com.its.projectservice.dto.ProjectResponse;

/** Defines project operations and project-to-issue lookup capabilities. */
public interface ProjectService {

    List<ProjectResponse> getAllProjects();

    /** Creates a project owned by the caller. */
    ProjectResponse createProject(Long callerUserId, ProjectRequest projectRequest);

    ProjectResponse getProjectById(Long id);

    /** Updates a project when the caller is its owner. */
    ProjectResponse updateProject(Long callerUserId, Long id, ProjectRequest projectRequest);

    void deleteProject(Long callerUserId, Long id);

    List<ProjectResponse> getProjectsByOwner(Long ownerId);

    List<IssueDto> getIssuesByProjectId(Long id);

    List<IssueDto> getIssuesByProjectName(String name);
}
