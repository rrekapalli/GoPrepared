package com.goprepared.api.repository;

import com.goprepared.api.domain.NotificationEntity;
import com.goprepared.api.domain.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<NotificationEntity, Long> {
    List<NotificationEntity> findByUserOrderByCreatedAtDesc(User user);
}
