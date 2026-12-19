package com.foundry.service;

import com.foundry.dto.StatsResponse;
import com.foundry.model.ItemStatus;
import com.foundry.model.ItemType;
import com.foundry.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatsService {

    private final ItemRepository itemRepository;

    public StatsService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public StatsResponse stats() {
        return new StatsResponse(
                itemRepository.countByTypeAndStatus(ItemType.LOST, ItemStatus.OPEN),
                itemRepository.countByTypeAndStatus(ItemType.FOUND, ItemStatus.OPEN),
                itemRepository.countByStatus(ItemStatus.RESOLVED));
    }
}
