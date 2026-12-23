package com.foundry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MessageRequest(
        @NotBlank(message = "Your name is required")
        @Size(max = 100)
        String fromName,

        @NotBlank(message = "Email or phone is required")
        @Size(max = 150)
        String fromContact,

        @NotBlank(message = "Write a message")
        @Size(max = 2000)
        String text,

        Long recipientUserId
) {}