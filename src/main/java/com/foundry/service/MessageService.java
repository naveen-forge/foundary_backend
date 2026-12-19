package com.foundry.service;

import com.foundry.dto.MessageRequest;
import com.foundry.dto.MessageResponse;
import com.foundry.exception.ApiException;
import com.foundry.model.Item;
import com.foundry.model.ItemStatus;
import com.foundry.model.Message;
import com.foundry.repository.ItemRepository;
import com.foundry.repository.MessageRepository;
import com.foundry.security.AuthUser;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ItemRepository itemRepository;

    public MessageService(MessageRepository messageRepository, ItemRepository itemRepository) {
        this.messageRepository = messageRepository;
        this.itemRepository = itemRepository;
    }

    /** Sends a message/claim on a notice. {@code sender} is null for guests. */
    @Transactional
    public MessageResponse send(Long itemId, AuthUser sender, MessageRequest request) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Notice " + itemId + " was not found."));

        if (item.getStatus() == ItemStatus.RESOLVED) {
            throw ApiException.conflict("This notice has already been resolved.");
        }
        if (sender != null && item.getOwner().getId().equals(sender.id())) {
            throw ApiException.badRequest("You can't send a message on your own notice.");
        }

        Message saved = messageRepository.save(new Message(
                item,
                sender == null ? null : sender.id(),
                request.fromName().trim(),
                request.fromContact().trim(),
                request.text().trim()));
        return MessageResponse.from(saved, itemId);
    }

    /** Only the person who posted the notice may read the messages left on it. */
    @Transactional(readOnly = true)
    public List<MessageResponse> listForOwner(Long itemId, AuthUser principal) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Notice " + itemId + " was not found."));
        if (!item.getOwner().getId().equals(principal.id())) {
            throw ApiException.forbidden("Only the person who posted this notice can read its messages.");
        }
        return messageRepository.findByItemIdOrderByCreatedAtAsc(itemId).stream()
                .map(m -> MessageResponse.from(m, itemId))
                .toList();
    }
}
