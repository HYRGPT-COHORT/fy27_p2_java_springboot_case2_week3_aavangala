package com.its.issueservice.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.its.issueservice.dto.ProjectDto;

/** OpenFeign contract used to verify project ownership and locate an owner's projects. */
@FeignClient(name = "project-service")
public interface ProjectClient {

    @GetMapping("/api/projects/{id}")
    ProjectDto getProjectById(@PathVariable("id") Long id);

    @GetMapping("/api/projects/owner/{ownerId}")
    List<ProjectDto> getProjectsByOwner(@PathVariable("ownerId") Long ownerId);
}
