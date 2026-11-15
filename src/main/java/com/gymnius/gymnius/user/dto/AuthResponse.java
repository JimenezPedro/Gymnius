package com.gymnius.gymnius.user.dto;


import com.gymnius.gymnius.user.model.Role;

public record AuthResponse(
        String token,
        Long userId,
        String username,
        String email,
        Role role
) {}