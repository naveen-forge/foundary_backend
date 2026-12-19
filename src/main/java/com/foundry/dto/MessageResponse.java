package com.foundry.dto;

import com.foundry.model.Message;
import java.time.Instant;

public record MessageResponse(Long id, Long itemId, Long fromUserId, String fromName, String fromContact,
                              String text, Instant createdAt) {

    public static MessageResponse from(Message m, Long itemId) {
        return new MessageResponse(m.getId(), itemId, m.getFromUserId(), m.getFromName(),
                m.getFromContact(), m.getText(), m.getCreatedAt());
    }
}
