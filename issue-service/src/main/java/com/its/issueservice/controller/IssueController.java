package com.its.issueservice.controller;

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

import com.its.issueservice.dto.CreateIssueRequest;
import com.its.issueservice.dto.IssueResponse;
import com.its.issueservice.dto.UpdateIssueRequest;
import com.its.issueservice.service.IssueService;

@RestController
@RequestMapping("/api/issues")
@Tag(name = "Issues", description = "Issue management and issue lookup operations")
/** Exposes issue APIs and delegates business rules and authorization to {@link IssueService}. */
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @GetMapping
    public ResponseEntity<List<IssueResponse>> getAllIssues() {
        return ResponseEntity.ok(issueService.getAllIssues());
    }

    @PostMapping
        @Operation(summary = "Create an issue", description = "Requires X-User-Id for the PROJECT_OWNER of the referenced project.", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = "{\n  \"summary\": \"Add dashboard filters\",\n  \"project\": 1,\n  \"description\": \"Filter issues by status\",\n  \"priority\": \"HIGH\",\n  \"assignee\": 2,\n  \"status\": \"OPEN\"\n}"))))
    public ResponseEntity<IssueResponse> createIssue(@Parameter(description = "Caller user ID; must own the referenced project", required = true) @RequestHeader("X-User-Id") Long callerUserId,
            @Valid @RequestBody CreateIssueRequest createIssueRequest) {
        return new ResponseEntity<>(issueService.createIssue(callerUserId, createIssueRequest), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<IssueResponse> getIssueById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(issueService.getIssueById(id));
    }

    @PutMapping("/{id}")
        @Operation(summary = "Update an issue", description = "Requires X-User-Id for the ASSIGNEE of this issue. Project and assignee cannot be changed.", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = "{\n  \"summary\": \"Add dashboard filters\",\n  \"description\": \"Filter issues by status\",\n  \"priority\": \"HIGH\",\n  \"status\": \"IN_PROGRESS\"\n}"))))
    public ResponseEntity<IssueResponse> updateIssue(@Parameter(description = "Caller user ID; must be this issue's ASSIGNEE", required = true) @RequestHeader("X-User-Id") Long callerUserId,
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateIssueRequest updateIssueRequest) {
        return ResponseEntity.ok(issueService.updateIssue(callerUserId, id, updateIssueRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteIssue(@Parameter(description = "Caller user ID; must be this issue's ASSIGNEE", required = true) @RequestHeader("X-User-Id") Long callerUserId,
            @PathVariable("id") Long id) {
        issueService.deleteIssue(callerUserId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/project/{projectId}")
    public ResponseEntity<List<IssueResponse>> getIssuesByProject(@PathVariable("projectId") Long projectId) {
        return ResponseEntity.ok(issueService.getIssuesByProject(projectId));
    }

    @GetMapping("/owner/{ownerId}")
    @Operation(summary = "Get issues for a project owner", description = "Returns issues in every project owned by the specified user ID.")
    public ResponseEntity<List<IssueResponse>> getIssuesByOwner(@PathVariable("ownerId") Long ownerId) {
        return ResponseEntity.ok(issueService.getIssuesByOwner(ownerId));
    }

    @GetMapping("/assignee/{assigneeId}")
    public ResponseEntity<List<IssueResponse>> getIssuesByAssignee(@PathVariable("assigneeId") Long assigneeId) {
        return ResponseEntity.ok(issueService.getIssuesByAssignee(assigneeId));
    }
}
