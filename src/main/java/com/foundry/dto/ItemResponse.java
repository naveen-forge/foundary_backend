package com.foundry.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.foundry.model.Item;
import com.foundry.model.ItemStatus;
import com.foundry.model.ItemType;
import java.time.Instant;
import java.time.LocalDate;

/**
 * Field names intentionally match what the React app already uses
 * (type, title, category, description, location, date, image, status, ownerId ...).
 * messageCount is only filled in on the owner's own dashboard listing.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ItemResponse(
        Long id,
        ItemType type,
        String title,
        String category,
        String description,
        String location,
        LocalDate date,
        String image,
        ItemStatus status,
        Long ownerId,
        String ownerName,
        String contactEmail,
        String contactPhone,
        Instant createdAt,
        Long messageCount) {

    public static ItemResponse from(Item item, Long messageCount) {
        return new ItemResponse(
                item.getId(),
                item.getType(),
                item.getTitle(),
                item.getCategory(),
                item.getDescription(),
                item.getLocation(),
                item.getEventDate(),
                item.getImage() == null ? "" : item.getImage(),
                item.getStatus(),
                item.getOwner().getId(),
                item.getOwner().getName(),
                item.getOwner().getEmail(),
                item.getOwner().getPhone() == null ? "" : item.getOwner().getPhone(),
                item.getCreatedAt(),
                messageCount);
    }
}
