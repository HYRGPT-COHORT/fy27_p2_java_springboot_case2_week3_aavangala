package com.its.projectservice.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.its.projectservice.dto.IssueDto;
import com.its.projectservice.dto.ProjectRequest;
import com.its.projectservice.dto.ProjectResponse;
import com.its.projectservice.service.ProjectService;

@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projects", description = "Project management and project issue lookups")
/** Exposes project APIs; write endpoints identify the caller through the X-User-Id header. */
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {
        return ResponseEntity.ok(projectService.getAllProjects());
    }

    @PostMapping
        @Operation(summary = "Create a project", description = "Requires X-User-Id for a user with the PROJECT_OWNER role.", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = "{\n  \"projectName\": \"Issue Tracking System\",\n  \"startDate\": \"2026-08-13\",\n  \"endDate\": \"2026-10-01\"\n}"))))
    public ResponseEntity<ProjectResponse> createProject(@Parameter(description = "Caller user ID; must belong to a PROJECT_OWNER", required = true) @RequestHeader("X-User-Id") Long callerUserId,
            @Valid @RequestBody ProjectRequest projectRequest) {
        return new ResponseEntity<>(projectService.createProject(callerUserId, projectRequest), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> getProjectById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(projectService.getProjectById(id));
    }

    @PutMapping("/{id}")
        @Operation(summary = "Update a project", description = "Requires X-User-Id for the PROJECT_OWNER of this project.", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = "{\n  \"projectName\": \"Issue Tracking System\",\n  \"startDate\": \"2026-08-13\",\n  \"endDate\": \"2026-10-15\"\n}"))))
    public ResponseEntity<ProjectResponse> updateProject(@Parameter(description = "Caller user ID; must own this project", required = true) @RequestHeader("X-User-Id") Long callerUserId,
            @PathVariable("id") Long id,
            @Valid @RequestBody ProjectRequest projectRequest) {
        return ResponseEntity.ok(projectService.updateProject(callerUserId, id, projectRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProject(@Parameter(description = "Caller user ID; must own this project", required = true) @RequestHeader("X-User-Id") Long callerUserId,
            @PathVariable("id") Long id) {
        projectService.deleteProject(callerUserId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/issues")
    public ResponseEntity<List<IssueDto>> getIssuesByProjectId(@PathVariable("id") Long id) {
        return ResponseEntity.ok(projectService.getIssuesByProjectId(id));
    }

    @GetMapping("/projectName/{name}/issues")
    public ResponseEntity<List<IssueDto>> getIssuesByProjectName(@PathVariable("name") String name) {
        return ResponseEntity.ok(projectService.getIssuesByProjectName(name));
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<ProjectResponse>> getProjectsByOwner(@PathVariable("ownerId") Long ownerId) {
        return ResponseEntity.ok(projectService.getProjectsByOwner(ownerId));
    }
}
