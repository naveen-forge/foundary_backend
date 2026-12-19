package com.foundry.dto;

import com.foundry.model.ItemStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "Status is required") ItemStatus status) {
}
