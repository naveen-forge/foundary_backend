package com.foundry.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.foundry.exception.ApiException;

/** Whether the notice is about something lost or something found. JSON form is lowercase. */
public enum ItemType {
    LOST,
    FOUND;

    @JsonValue
    public String toJson() {
        return name().toLowerCase();
    }

    @JsonCreator
    public static ItemType fromJson(String value) {
        return parse(value);
    }

    public static ItemType parse(String value) {
        if (value == null) {
            throw ApiException.badRequest("Item type is required (lost or found).");
        }
        try {
            return valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw ApiException.badRequest("Unknown item type '" + value + "'. Use 'lost' or 'found'.");
        }
    }
}
