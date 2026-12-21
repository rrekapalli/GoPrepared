package com.goprepared.api.repository;

import com.goprepared.api.domain.TicketEntity;
import com.goprepared.api.domain.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<TicketEntity, Long> {
    List<TicketEntity> findByUserOrderByUpdatedAtDesc(User user);
}
