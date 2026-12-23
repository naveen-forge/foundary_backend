package com.foundry.dto;

import com.foundry.model.Message;
import java.time.Instant;

public record MessageResponse(
        Long id,
        Long itemId,
        Long fromUserId,
        Long toUserId,
        String fromName,
        String fromContact,
        String text,
        Instant createdAt
) {
    public static MessageResponse from(Message message, Long itemId) {
        return new MessageResponse(
                message.getId(),
                itemId,
                message.getFromUserId(),
                message.getToUserId(),
                message.getFromName(),
                message.getFromContact(),
                message.getText(),
                message.getCreatedAt()
        );
    }
}