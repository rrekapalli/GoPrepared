package com.goprepared.api.repository;

import com.goprepared.api.domain.TicketCommentEntity;
import com.goprepared.api.domain.TicketEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketCommentRepository extends JpaRepository<TicketCommentEntity, Long> {
    List<TicketCommentEntity> findByTicketOrderByCreatedAtAsc(TicketEntity ticket);
}
