package com.goprepared.api.repository;

import com.goprepared.api.domain.CommunityInsightConfirmationEntity;
import com.goprepared.api.domain.CommunityInsightEntity;
import com.goprepared.api.domain.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommunityInsightConfirmationRepository
        extends JpaRepository<CommunityInsightConfirmationEntity, Long> {
    Optional<CommunityInsightConfirmationEntity> findByInsightAndUser(CommunityInsightEntity insight, User user);

    long countByInsight(CommunityInsightEntity insight);
}
