package com.its.issueservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.its.issueservice.entity.Issue;

/** Spring Data repository for issue persistence and project/assignee-based queries. */
@Repository
public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findByProject(Long project);

    List<Issue> findByAssignee(Long assignee);

    List<Issue> findByProjectIn(List<Long> projectIds);
}
