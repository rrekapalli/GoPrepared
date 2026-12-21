package com.goprepared.api.repository;

import com.goprepared.api.domain.UserPreferencesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPreferencesRepository extends JpaRepository<UserPreferencesEntity, Long> {
    java.util.List<UserPreferencesEntity> findByCommunityAlertsTrue();
}
