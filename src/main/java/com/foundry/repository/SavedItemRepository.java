package com.foundry.repository;

import com.foundry.model.SavedItem;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedItemRepository extends JpaRepository<SavedItem, Long> {

    @EntityGraph(attributePaths = {"item", "item.owner"})
    List<SavedItem> findByUserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByUserIdAndItemId(Long userId, Long itemId);

    void deleteByUserIdAndItemId(Long userId, Long itemId);
}
