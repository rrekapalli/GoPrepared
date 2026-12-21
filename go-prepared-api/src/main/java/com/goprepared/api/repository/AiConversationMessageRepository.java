package com.goprepared.api.repository;

import com.goprepared.api.domain.AiConversationEntity;
import com.goprepared.api.domain.AiConversationMessageEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiConversationMessageRepository extends JpaRepository<AiConversationMessageEntity, Long> {
    List<AiConversationMessageEntity> findByConversationOrderByCreatedAtAsc(AiConversationEntity conversation);
}
