package com.goprepared.api.repository;

import com.goprepared.api.domain.AiConversationEntity;
import com.goprepared.api.domain.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiConversationRepository extends JpaRepository<AiConversationEntity, Long> {
    List<AiConversationEntity> findByUserOrderByUpdatedAtDesc(User user);
}
