package com.foundry.dto;

public record AuthResponse(String token, UserResponse user) {
}
