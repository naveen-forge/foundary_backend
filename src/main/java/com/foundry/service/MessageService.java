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

    public MessageService(
            MessageRepository messageRepository,
            ItemRepository itemRepository
    ) {
        this.messageRepository = messageRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public MessageResponse send(
            Long itemId,
            AuthUser sender,
            MessageRequest request
    ) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() ->
                        ApiException.notFound("Notice " + itemId + " was not found."));

        if (item.getStatus() == ItemStatus.RESOLVED) {
            throw ApiException.conflict("This notice has already been resolved.");
        }

        Long recipientUserId = item.getOwner().getId();

        // The item owner is replying to a signed-in person who contacted them.
        if (sender != null && item.getOwner().getId().equals(sender.id())) {
            recipientUserId = request.recipientUserId();

            if (recipientUserId == null) {
                throw ApiException.badRequest(
                        "Choose a signed-in sender to reply to."
                );
            }

            if (!messageRepository.existsByItemIdAndFromUserId(
                    itemId,
                    recipientUserId
            )) {
                throw ApiException.forbidden(
                        "You can reply only to someone who contacted you about this notice."
                );
            }
        }

        Message saved = messageRepository.save(new Message(
                item,
                sender == null ? null : sender.id(),
                recipientUserId,
                request.fromName().trim(),
                request.fromContact().trim(),
                request.text().trim()
        ));

        return MessageResponse.from(saved, itemId);
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> listForOwner(
            Long itemId,
            AuthUser principal
    ) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() ->
                        ApiException.notFound("Notice " + itemId + " was not found."));

        List<Message> messages = item.getOwner().getId().equals(principal.id())
                ? messageRepository.findByItemIdOrderByCreatedAtAsc(itemId)
                : messageRepository.findThreadForParticipant(itemId, principal.id());

        return messages.stream()
                .map(message -> MessageResponse.from(message, itemId))
                .toList();
    }
}