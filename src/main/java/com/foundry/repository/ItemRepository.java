package com.foundry.repository;

import com.foundry.model.Item;
import com.foundry.model.ItemStatus;
import com.foundry.model.ItemType;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    // Fetch the owner in the same query so listing N notices doesn't fire N extra selects.
    @Override
    @EntityGraph(attributePaths = "owner")
    Page<Item> findAll(Specification<Item> spec, Pageable pageable);

    @EntityGraph(attributePaths = "owner")
    List<Item> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    long countByTypeAndStatus(ItemType type, ItemStatus status);

    long countByStatus(ItemStatus status);
}
