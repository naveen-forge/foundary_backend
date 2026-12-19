package com.foundry.dto;

/** Powers the three counters in the homepage hero. */
public record StatsResponse(long activeLost, long activeFound, long resolved) {
}
