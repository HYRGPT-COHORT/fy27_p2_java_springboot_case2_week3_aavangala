package com.its.issueservice.service;

import java.util.List;

import com.its.issueservice.dto.CreateIssueRequest;
import com.its.issueservice.dto.IssueResponse;
import com.its.issueservice.dto.UpdateIssueRequest;

/** Defines issue operations and the caller identity required by protected write operations. */
public interface IssueService {

    List<IssueResponse> getAllIssues();

    /** Creates an issue after authorizing the caller as the owner of its project. */
    IssueResponse createIssue(Long callerUserId, CreateIssueRequest createIssueRequest);

    IssueResponse getIssueById(Long id);

    /** Updates an issue after authorizing the caller as its assigned user. */
    IssueResponse updateIssue(Long callerUserId, Long id, UpdateIssueRequest updateIssueRequest);

    void deleteIssue(Long callerUserId, Long id);

    List<IssueResponse> getIssuesByProject(Long projectId);

    List<IssueResponse> getIssuesByOwner(Long ownerId);

    List<IssueResponse> getIssuesByAssignee(Long assigneeId);
}
