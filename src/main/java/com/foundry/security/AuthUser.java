package com.foundry.security;

/** The signed-in user, rebuilt from the JWT on every request. Injected with @AuthenticationPrincipal. */
public record AuthUser(Long id, String email, String name) {
}
