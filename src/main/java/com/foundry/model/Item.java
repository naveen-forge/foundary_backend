package com.foundry.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

/** A lost or found notice pinned to the board. */
@Entity
@Table(name = "items", indexes = {
        @Index(name = "idx_items_owner", columnList = "owner_id"),
        @Index(name = "idx_items_status_type", columnList = "status, type"),
        @Index(name = "idx_items_created_at", columnList = "created_at")
})
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ItemType type;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 60)
    private String category;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false, length = 200)
    private String location;

    /** The day the item was lost or found (not the day the notice was posted). */
    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    /** Optional photo, stored as a base64 data URL exactly like the React app produces it. */
    @Column(columnDefinition = "text")
    private String image;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ItemStatus status = ItemStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Item() {
        // required by JPA
    }

    public Item(User owner) {
        this.owner = owner;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public ItemType getType() { return type; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getLocation() { return location; }
    public LocalDate getEventDate() { return eventDate; }
    public String getImage() { return image; }
    public ItemStatus getStatus() { return status; }
    public User getOwner() { return owner; }
    public Instant getCreatedAt() { return createdAt; }

    public void setType(ItemType type) { this.type = type; }
    public void setTitle(String title) { this.title = title; }
    public void setCategory(String category) { this.category = category; }
    public void setDescription(String description) { this.description = description; }
    public void setLocation(String location) { this.location = location; }
    public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public void setImage(String image) { this.image = image; }
    public void setStatus(ItemStatus status) { this.status = status; }
}
