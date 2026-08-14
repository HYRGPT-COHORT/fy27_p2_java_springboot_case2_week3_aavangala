package com.its.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request payload for registering a user with a supported application role.
 */
public class CreateUserRequest {

    @Schema(description = "User's display name", example = "Jane Owner", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Name is required")
    private String name;

    @Schema(description = "Password used only for registration and login", example = "password123", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Password is required")
    private String password;

    @Schema(description = "Authorization role", allowableValues = {"PROJECT_OWNER", "ASSIGNEE"}, example = "PROJECT_OWNER", requiredMode = Schema.RequiredMode.REQUIRED)
    @Pattern(regexp = "PROJECT_OWNER|ASSIGNEE", message = "Role must be PROJECT_OWNER or ASSIGNEE")
    private String role;

    @Schema(description = "Unique email address", example = "jane@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    public CreateUserRequest() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
