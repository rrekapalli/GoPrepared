package com.goprepared.api.repository;

import com.goprepared.api.domain.Card;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.domain.SavedCardEntity;
import com.goprepared.api.domain.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedCardRepository extends JpaRepository<SavedCardEntity, Long> {
    List<SavedCardEntity> findByUserOrderByCreatedAtDesc(User user);

    Optional<SavedCardEntity> findByUserAndCard(User user, Card card);

    boolean existsByUserAndCard(User user, Card card);

    long countByUser(User user);

    long countByJourney(Journey journey);

    void deleteByUserAndCard(User user, Card card);
}
