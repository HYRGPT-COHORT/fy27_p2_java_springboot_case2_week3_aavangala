package com.its.projectservice.service.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.its.projectservice.client.IssueClient;
import com.its.projectservice.client.UserClient;
import com.its.projectservice.dto.IssueDto;
import com.its.projectservice.dto.UserDto;
import com.its.projectservice.entity.Project;
import com.its.projectservice.exception.ValidationException;
import com.its.projectservice.repository.ProjectRepository;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private IssueClient issueClient;

    @Mock
    private UserClient userClient;

    @InjectMocks
    private ProjectServiceImpl projectService;

    @Test
    void deleteProjectRejectsProjectWithIssues() {
        Long projectId = 1L;
        Long ownerId = 2L;
        Project project = new Project(projectId, "Issue Tracking System", LocalDate.now(), LocalDate.now(), ownerId);
        UserDto owner = new UserDto();
        owner.setRole("PROJECT_OWNER");

        when(projectRepository.findById(projectId)).thenReturn(Optional.of(project));
        when(userClient.getUserById(ownerId)).thenReturn(owner);
        when(issueClient.getIssuesByProject(projectId)).thenReturn(List.of(new IssueDto()));

        assertThrows(ValidationException.class, () -> projectService.deleteProject(ownerId, projectId));

        verify(projectRepository, never()).delete(project);
    }
}