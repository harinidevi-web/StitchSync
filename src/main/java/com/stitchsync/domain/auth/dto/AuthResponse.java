package com.stitchsync.domain.auth.dto;

import com.stitchsync.common.enums.Role;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        Long userId,
        String name,
        String email,
        Role role
) {}