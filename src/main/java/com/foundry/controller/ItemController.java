package com.foundry.controller;

import com.foundry.dto.ItemRequest;
import com.foundry.dto.ItemResponse;
import com.foundry.dto.MessageRequest;
import com.foundry.dto.MessageResponse;
import com.foundry.dto.PageResponse;
import com.foundry.dto.StatusRequest;
import com.foundry.security.AuthUser;
import com.foundry.service.ItemService;
import com.foundry.service.MessageService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    private final ItemService itemService;
    private final MessageService messageService;

    public ItemController(ItemService itemService, MessageService messageService) {
        this.itemService = itemService;
        this.messageService = messageService;
    }

    /** Browse page: search + filters + sort + paging. */
    @GetMapping
    public PageResponse<ItemResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "false") boolean includeResolved,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size) {
        return itemService.search(q, type, category, includeResolved, sort, page, size);
    }

    /** Dashboard: the caller's own notices (with message counts). */
    @GetMapping("/mine")
    public List<ItemResponse> mine(@AuthenticationPrincipal AuthUser user) {
        return itemService.mine(user);
    }

    @GetMapping("/{id}")
    public ItemResponse get(@PathVariable Long id) {
        return itemService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse create(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody ItemRequest request) {
        return itemService.create(user, request);
    }

    @PutMapping("/{id}")
    public ItemResponse update(@PathVariable Long id, @AuthenticationPrincipal AuthUser user,
                               @Valid @RequestBody ItemRequest request) {
        return itemService.update(id, user, request);
    }

    /** Mark resolved / reopen: body is {"status": "resolved"} or {"status": "open"}. */
    @PatchMapping("/{id}/status")
    public ItemResponse setStatus(@PathVariable Long id, @AuthenticationPrincipal AuthUser user,
                                  @Valid @RequestBody StatusRequest request) {
        return itemService.setStatus(id, user, request.status());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal AuthUser user) {
        itemService.delete(id, user);
    }

    /** Owners see their inbox; signed-in senders see their own thread. */
    @GetMapping("/{id}/messages")
    public List<MessageResponse> messages(
            @PathVariable Long id,
            @AuthenticationPrincipal AuthUser user
    ) {
        return messageService.listForOwner(id, user);
    }

    /** Public: guests and signed-in users can both contact the poster / send a claim. */
    @PostMapping("/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse sendMessage(@PathVariable Long id, @AuthenticationPrincipal AuthUser user,
                                       @Valid @RequestBody MessageRequest request) {
        return messageService.send(id, user, request);
    }
}
