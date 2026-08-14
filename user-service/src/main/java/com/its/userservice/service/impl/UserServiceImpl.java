package com.its.userservice.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.its.userservice.client.IssueClient;
import com.its.userservice.dto.CreateUserRequest;
import com.its.userservice.dto.IssueDto;
import com.its.userservice.dto.LoginRequest;
import com.its.userservice.dto.UserResponse;
import com.its.userservice.entity.User;
import com.its.userservice.entity.UserRole;
import com.its.userservice.exception.ConflictException;
import com.its.userservice.exception.ResourceNotFoundException;
import com.its.userservice.exception.UnauthorizedException;
import com.its.userservice.exception.ValidationException;
import com.its.userservice.repository.UserRepository;
import com.its.userservice.service.UserService;

/**
 * Manages user registration, credential verification, and user-to-issue lookup operations.
 * Public responses deliberately omit passwords.
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final IssueClient issueClient;

    public UserServiceImpl(UserRepository userRepository, IssueClient issueClient) {
        this.userRepository = userRepository;
        this.issueClient = issueClient;
    }

    @Override
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    /** Registers a user after validating the request and enforcing email uniqueness. */
    public UserResponse createUser(CreateUserRequest createUserRequest) {
        validateUser(createUserRequest);
        if (userRepository.findByEmail(createUserRequest.getEmail()).isPresent()) {
            throw new ConflictException("A user already exists with email: " + createUserRequest.getEmail());
        }
        User user = toEntity(createUserRequest);
        user.setUserId(null);
        User saved = userRepository.save(user);
        return toResponse(saved);
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return toResponse(user);
    }

    @Override
    /** Verifies credentials and returns a password-free response for the matching user. */
    public UserResponse login(LoginRequest loginRequest) {
        if (loginRequest.getEmail() == null || loginRequest.getEmail().isBlank()
                || loginRequest.getPassword() == null || loginRequest.getPassword().isBlank()) {
            throw new ValidationException("Email and password are required");
        }
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!user.getPassword().equals(loginRequest.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        return toResponse(user);
    }

    @Override
    public List<IssueDto> getIssuesByUserId(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return issueClient.getIssuesByAssignee(user.getUserId());
    }

    @Override
    public List<IssueDto> getIssuesByUsername(String username) {
        User user = userRepository.findByName(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with name: " + username));
        return issueClient.getIssuesByAssignee(user.getUserId());
    }

    private UserResponse toResponse(User user) {
        // Do not expose the persisted password in any API response.
        return new UserResponse(user.getUserId(), user.getName(), user.getRole().name(), user.getEmail());
    }

    private User toEntity(CreateUserRequest request) {
        return new User(null, request.getName(), request.getPassword(),
                UserRole.valueOf(request.getRole()), request.getEmail());
    }

    private void validateUser(CreateUserRequest request) {
        if (request.getName() == null || request.getName().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()
                || request.getRole() == null || request.getRole().isBlank()) {
            throw new ValidationException("Name, email, password, and role are required");
        }
        if (!request.getEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ValidationException("Email must be valid");
        }
        try {
            UserRole.valueOf(request.getRole());
        } catch (IllegalArgumentException ex) {
            throw new ValidationException("Role must be PROJECT_OWNER or ASSIGNEE");
        }
    }
}
