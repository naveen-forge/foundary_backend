package com.foundry.repository;

import com.foundry.model.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByItemIdOrderByCreatedAtAsc(Long itemId);

    @Query("""
        select m from Message m
        where m.item.id = :itemId
        and (m.fromUserId = :userId or m.toUserId = :userId)
        order by m.createdAt asc
    """)
    List<Message> findThreadForParticipant(
            @Param("itemId") Long itemId,
            @Param("userId") Long userId
    );

    boolean existsByItemIdAndFromUserId(Long itemId, Long fromUserId);

    interface MessageCount {
        Long getItemId();
        Long getTotal();
    }

    @Query("""
        select m.item.id as itemId, count(m) as total
        from Message m
        where m.item.owner.id = :ownerId
        group by m.item.id
    """)
    List<MessageCount> countByItemOwner(@Param("ownerId") Long ownerId);
}