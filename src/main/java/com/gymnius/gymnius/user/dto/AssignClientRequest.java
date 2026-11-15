package com.gymnius.gymnius.user.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignClientRequest(
        @NotBlank(message = "Debes indicar el email o username del asesorado")
        String clientIdentifier
) {}