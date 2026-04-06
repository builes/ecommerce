package com.example.app.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RoleRequest(
        @NotBlank String name
) {}
