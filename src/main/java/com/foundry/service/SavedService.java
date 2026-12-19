package com.foundry.service;

import com.foundry.dto.ItemResponse;
import com.foundry.exception.ApiException;
import com.foundry.model.Item;
import com.foundry.model.SavedItem;
import com.foundry.repository.ItemRepository;
import com.foundry.repository.SavedItemRepository;
import com.foundry.repository.UserRepository;
import com.foundry.security.AuthUser;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SavedService {

    private final SavedItemRepository savedItemRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    public SavedService(SavedItemRepository savedItemRepository, ItemRepository itemRepository,
                        UserRepository userRepository) {
        this.savedItemRepository = savedItemRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> list(AuthUser principal) {
        return savedItemRepository.findByUserIdOrderByCreatedAtDesc(principal.id()).stream()
                .map(saved -> ItemResponse.from(saved.getItem(), null))
                .toList();
    }

    /** Idempotent: saving something that's already saved is a no-op. */
    @Transactional
    public void save(AuthUser principal, Long itemId) {
        if (savedItemRepository.existsByUserIdAndItemId(principal.id(), itemId)) {
            return;
        }
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Notice " + itemId + " was not found."));
        savedItemRepository.save(new SavedItem(userRepository.getReferenceById(principal.id()), item));
    }

    @Transactional
    public void unsave(AuthUser principal, Long itemId) {
        savedItemRepository.deleteByUserIdAndItemId(principal.id(), itemId);
    }
}
