package com.foundry.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.foundry.exception.ApiException;

/** Lifecycle of a notice. A resolved notice means the item went back to its owner. */
public enum ItemStatus {
    OPEN,
    RESOLVED;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static ItemStatus fromJson(String value) {
        if (value == null) {
            throw ApiException.badRequest("Status is required (open or resolved).");
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest("Unknown status '" + value + "'. Use 'open' or 'resolved'.");
        }
    }
}
