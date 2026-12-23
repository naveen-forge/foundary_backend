package com.foundry.model;

import jakarta.persistence.*;
import java.time.Instant;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "messages", indexes = @Index(name = "idx_messages_item", columnList = "item_id"))
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Item item;

    @Column(name = "from_user_id")
    private Long fromUserId;

    @Column(name = "to_user_id")
    private Long toUserId;

    @Column(name = "from_name", nullable = false, length = 100)
    private String fromName;

    @Column(name = "from_contact", nullable = false, length = 150)
    private String fromContact;

    @Column(name = "body", nullable = false, length = 2000)
    private String text;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Message() {}

    public Message(
            Item item,
            Long fromUserId,
            Long toUserId,
            String fromName,
            String fromContact,
            String text
    ) {
        this.item = item;
        this.fromUserId = fromUserId;
        this.toUserId = toUserId;
        this.fromName = fromName;
        this.fromContact = fromContact;
        this.text = text;
    }

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Item getItem() { return item; }
    public Long getFromUserId() { return fromUserId; }
    public Long getToUserId() { return toUserId; }
    public String getFromName() { return fromName; }
    public String getFromContact() { return fromContact; }
    public String getText() { return text; }
    public Instant getCreatedAt() { return createdAt; }
}