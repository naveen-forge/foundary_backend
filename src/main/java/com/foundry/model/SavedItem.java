package com.foundry.model;

import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** A bookmark: "user X saved notice Y". */
@Entity
@Table(name = "saved_items", uniqueConstraints = @UniqueConstraint(name = "uk_saved_user_item", columnNames = {"user_id", "item_id"}))
public class SavedItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Item item;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected SavedItem() {
        // required by JPA
    }

    public SavedItem(User user, Item item) {
        this.user = user;
        this.item = item;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Item getItem() { return item; }
    public Instant getCreatedAt() { return createdAt; }
}
