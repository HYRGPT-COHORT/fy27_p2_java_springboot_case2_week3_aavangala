package com.its.userservice.service;

import java.util.List;

import com.its.userservice.dto.IssueDto;
import com.its.userservice.dto.CreateUserRequest;
import com.its.userservice.dto.LoginRequest;
import com.its.userservice.dto.UserResponse;

/** Defines user registration, credential verification, and user-to-issue lookup operations. */
public interface UserService {

    List<UserResponse> getAllUsers();

    UserResponse createUser(CreateUserRequest createUserRequest);

    UserResponse getUserById(Long id);

    /** Verifies supplied credentials and returns a password-free user response. */
    UserResponse login(LoginRequest loginRequest);

    List<IssueDto> getIssuesByUserId(Long id);

    List<IssueDto> getIssuesByUsername(String username);
}
