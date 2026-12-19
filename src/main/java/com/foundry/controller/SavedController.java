package com.foundry.controller;

import com.foundry.dto.ItemResponse;
import com.foundry.security.AuthUser;
import com.foundry.service.SavedService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/saved")
public class SavedController {

    private final SavedService savedService;

    public SavedController(SavedService savedService) {
        this.savedService = savedService;
    }

    @GetMapping
    public List<ItemResponse> list(@AuthenticationPrincipal AuthUser user) {
        return savedService.list(user);
    }

    @PutMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@PathVariable Long itemId, @AuthenticationPrincipal AuthUser user) {
        savedService.save(user, itemId);
    }

    @DeleteMapping("/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsave(@PathVariable Long itemId, @AuthenticationPrincipal AuthUser user) {
        savedService.unsave(user, itemId);
    }
}
