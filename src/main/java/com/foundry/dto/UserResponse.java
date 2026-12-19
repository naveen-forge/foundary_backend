package com.foundry.dto;

import com.foundry.model.User;
import java.time.Instant;

public record UserResponse(Long id, String name, String email, String phone, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(),
                user.getPhone() == null ? "" : user.getPhone(), user.getCreatedAt());
    }
}
