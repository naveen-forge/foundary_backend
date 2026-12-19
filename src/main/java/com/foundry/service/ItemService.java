package com.foundry.service;

import com.foundry.dto.ItemRequest;
import com.foundry.dto.ItemResponse;
import com.foundry.dto.PageResponse;
import com.foundry.exception.ApiException;
import com.foundry.model.Item;
import com.foundry.model.ItemStatus;
import com.foundry.model.ItemType;
import com.foundry.model.User;
import com.foundry.repository.ItemRepository;
import com.foundry.repository.MessageRepository;
import com.foundry.repository.UserRepository;
import com.foundry.security.AuthUser;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ItemService {

    private static final int MAX_PAGE_SIZE = 100;

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    public ItemService(ItemRepository itemRepository, UserRepository userRepository,
                       MessageRepository messageRepository) {
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
    }

    // ------------------------------------------------------------------ reads

    @Transactional(readOnly = true)
    public PageResponse<ItemResponse> search(String q, String type, String category, boolean includeResolved,
                                             String sort, int page, int size) {
        ItemType typeFilter = isBlankOrAll(type) ? null : ItemType.parse(type);
        String categoryFilter = isBlankOrAll(category) ? null : category.trim();

        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE), sortFor(sort));
        Specification<Item> spec = buildSpec(q, typeFilter, categoryFilter, includeResolved);

        Page<ItemResponse> result = itemRepository.findAll(spec, pageable).map(i -> ItemResponse.from(i, null));
        return PageResponse.of(result);
    }

    @Transactional(readOnly = true)
    public ItemResponse get(Long id) {
        return ItemResponse.from(find(id), null);
    }

    /** The signed-in user's own notices, each with how many messages it has received. */
    @Transactional(readOnly = true)
    public List<ItemResponse> mine(AuthUser principal) {
        Map<Long, Long> counts = new HashMap<>();
        messageRepository.countByItemOwner(principal.id())
                .forEach(c -> counts.put(c.getItemId(), c.getTotal()));

        return itemRepository.findByOwnerIdOrderByCreatedAtDesc(principal.id()).stream()
                .map(item -> ItemResponse.from(item, counts.getOrDefault(item.getId(), 0L)))
                .toList();
    }

    // ----------------------------------------------------------------- writes

    @Transactional
    public ItemResponse create(AuthUser principal, ItemRequest request) {
        User owner = userRepository.findById(principal.id())
                .orElseThrow(() -> ApiException.unauthorized("This account no longer exists."));
        Item item = new Item(owner);
        apply(item, request);
        return ItemResponse.from(itemRepository.save(item), null);
    }

    @Transactional
    public ItemResponse update(Long id, AuthUser principal, ItemRequest request) {
        Item item = findOwned(id, principal);
        apply(item, request);
        return ItemResponse.from(item, null);
    }

    @Transactional
    public ItemResponse setStatus(Long id, AuthUser principal, ItemStatus status) {
        Item item = findOwned(id, principal);
        item.setStatus(status);
        return ItemResponse.from(item, null);
    }

    @Transactional
    public void delete(Long id, AuthUser principal) {
        // Messages and bookmarks go with it via ON DELETE CASCADE in the database.
        itemRepository.delete(findOwned(id, principal));
    }

    // ---------------------------------------------------------------- helpers

    Item find(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Notice " + id + " was not found."));
    }

    private Item findOwned(Long id, AuthUser principal) {
        Item item = find(id);
        if (!item.getOwner().getId().equals(principal.id())) {
            throw ApiException.forbidden("Only the person who posted this notice can change it.");
        }
        return item;
    }

    private void apply(Item item, ItemRequest request) {
        // The server runs in UTC but users don't (e.g. India is UTC+5:30), so allow "tomorrow" in UTC
        // rather than rejecting someone's perfectly valid local "today".
        if (request.date().isAfter(LocalDate.now(ZoneOffset.UTC).plusDays(1))) {
            throw ApiException.badRequest("The date cannot be in the future.");
        }
        item.setType(request.type());
        item.setTitle(request.title().trim());
        item.setCategory(request.category().trim());
        item.setDescription(request.description().trim());
        item.setLocation(request.location().trim());
        item.setEventDate(request.date());
        item.setImage(request.image() == null || request.image().isBlank() ? null : request.image());
    }

    private static boolean isBlankOrAll(String value) {
        return value == null || value.isBlank() || value.equalsIgnoreCase("all");
    }

    private static Sort sortFor(String sort) {
        if (sort == null) {
            return Sort.by(Sort.Direction.DESC, "createdAt");
        }
        return switch (sort.toLowerCase()) {
            case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
            case "az" -> Sort.by(Sort.Order.asc("title").ignoreCase());
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }

    /**
     * Builds the WHERE clause only from the filters that were actually supplied.
     * (A Specification avoids the "could not determine data type of parameter" error that
     * PostgreSQL throws for "(:q is null or ...)" style JPQL.)
     */
    private static Specification<Item> buildSpec(String q, ItemType type, String category, boolean includeResolved) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (!includeResolved) {
                predicates.add(cb.equal(root.get("status"), ItemStatus.OPEN));
            }
            if (type != null) {
                predicates.add(cb.equal(root.get("type"), type));
            }
            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (q != null && !q.isBlank()) {
                String escaped = q.trim().toLowerCase()
                        .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
                String pattern = "%" + escaped + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern, '\\'),
                        cb.like(cb.lower(root.get("description")), pattern, '\\'),
                        cb.like(cb.lower(root.get("location")), pattern, '\\')));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
