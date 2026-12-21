package com.goprepared.api.config;

import com.goprepared.api.domain.PartnerApiKeyEntity;
import com.goprepared.api.repository.PartnerApiKeyRepository;
import com.goprepared.api.service.PartnerPreparationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class PartnerKeyBootstrap {

    private final PartnerApiKeyRepository partnerApiKeyRepository;

    @Value("${goprepared.partner.bootstrap-key:}")
    private String bootstrapKey;

    @Bean
    CommandLineRunner seedPartnerKey() {
        return args -> {
            if (bootstrapKey == null || bootstrapKey.isBlank()) {
                return;
            }
            String hash = PartnerPreparationService.sha256(bootstrapKey);
            if (partnerApiKeyRepository.findByApiKeyHashAndActiveTrue(hash).isEmpty()) {
                partnerApiKeyRepository.save(PartnerApiKeyEntity.builder()
                        .name("bootstrap")
                        .apiKeyHash(hash)
                        .quotaPerDay(1000)
                        .active(true)
                        .build());
                log.info("Bootstrapped partner API key");
            }
        };
    }
}
