package com.goprepared.api.repository;

import com.goprepared.api.domain.PartnerApiKeyEntity;
import com.goprepared.api.domain.PartnerApiUsageEntity;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartnerApiUsageRepository extends JpaRepository<PartnerApiUsageEntity, Long> {
    Optional<PartnerApiUsageEntity> findByApiKeyAndUsageDate(PartnerApiKeyEntity apiKey, LocalDate usageDate);
}
