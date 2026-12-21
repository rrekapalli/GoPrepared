package com.goprepared.api.repository;

import com.goprepared.api.domain.PartnerApiKeyEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartnerApiKeyRepository extends JpaRepository<PartnerApiKeyEntity, Long> {
    Optional<PartnerApiKeyEntity> findByApiKeyHashAndActiveTrue(String apiKeyHash);
}
