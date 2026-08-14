package com.its.userservice.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.its.userservice.dto.CreateUserRequest;
import com.its.userservice.dto.IssueDto;
import com.its.userservice.dto.LoginRequest;
import com.its.userservice.dto.UserResponse;
import com.its.userservice.service.UserService;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User registration, login, and assigned issue lookups")
/** Exposes registration, login, user lookup, and assigned-issue lookup endpoints. */
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping
        @Operation(summary = "Create a user", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = "{\n  \"name\": \"Jane Owner\",\n  \"password\": \"password123\",\n  \"role\": \"PROJECT_OWNER\",\n  \"email\": \"jane@example.com\"\n}"))))
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest createUserRequest) {
        return new ResponseEntity<>(userService.createUser(createUserRequest), HttpStatus.CREATED);
    }

    @PostMapping("/login")
        @Operation(summary = "Log in", description = "Returns user details without the password.", requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(examples = @ExampleObject(value = "{\n  \"email\": \"jane@example.com\",\n  \"password\": \"password123\"\n}"))))
    public ResponseEntity<UserResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        return ResponseEntity.ok(userService.login(loginRequest));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/{id}/issues")
    public ResponseEntity<List<IssueDto>> getIssuesByUserId(@PathVariable("id") Long id) {
        return ResponseEntity.ok(userService.getIssuesByUserId(id));
    }

    @GetMapping("/username/{username}/issues")
    public ResponseEntity<List<IssueDto>> getIssuesByUsername(@PathVariable("username") String username) {
        return ResponseEntity.ok(userService.getIssuesByUsername(username));
    }
}
