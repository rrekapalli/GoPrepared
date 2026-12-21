package com.goprepared.api.repository;

import com.goprepared.api.domain.DevicePushTokenEntity;
import com.goprepared.api.domain.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DevicePushTokenRepository extends JpaRepository<DevicePushTokenEntity, Long> {
    Optional<DevicePushTokenEntity> findByUserAndToken(User user, String token);
}
