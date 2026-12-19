package com.foundry.repository;

import com.foundry.model.Message;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByItemIdOrderByCreatedAtAsc(Long itemId);

    /** Projection used to show "3 messages" badges on the owner's dashboard in one query. */
    interface MessageCount {
        Long getItemId();

        Long getTotal();
    }

    @Query("select m.item.id as itemId, count(m) as total "
            + "from Message m where m.item.owner.id = :ownerId group by m.item.id")
    List<MessageCount> countByItemOwner(@Param("ownerId") Long ownerId);
}
