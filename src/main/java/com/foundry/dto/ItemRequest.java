package com.foundry.dto;

import com.foundry.model.ItemType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ItemRequest(
        @NotNull(message = "Choose lost or found") ItemType type,
        @NotBlank(message = "Give the item a short, clear title") @Size(max = 150) String title,
        @NotBlank(message = "Category is required") @Size(max = 60) String category,
        @NotBlank(message = "Add a few sentences of description") @Size(max = 2000) String description,
        @NotBlank(message = "Where did this happen, roughly?") @Size(max = 200) String location,
        @NotNull(message = "Pick a date") LocalDate date,
        @Size(max = 5_000_000, message = "Image is too large") String image) {
}
