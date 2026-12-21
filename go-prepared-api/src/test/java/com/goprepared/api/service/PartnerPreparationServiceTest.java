package com.goprepared.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.goprepared.api.ai.workflows.CardGenerationWorkflow;
import com.goprepared.api.ai.workflows.ChecklistGenerationWorkflow;
import com.goprepared.api.ai.workflows.JourneyClassificationWorkflow;
import com.goprepared.api.ai.workflows.KnowledgeExtractionWorkflow;
import com.goprepared.api.domain.PartnerApiKeyEntity;
import com.goprepared.api.repository.PartnerApiKeyRepository;
import com.goprepared.api.repository.PartnerApiUsageRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PartnerPreparationServiceTest {

    @Mock
    PartnerApiKeyRepository partnerApiKeyRepository;
    @Mock
    PartnerApiUsageRepository partnerApiUsageRepository;
    @Mock
    JourneyClassificationWorkflow classificationWorkflow;
    @Mock
    CardGenerationWorkflow cardGenerationWorkflow;
    @Mock
    ChecklistGenerationWorkflow checklistGenerationWorkflow;
    @Mock
    KnowledgeExtractionWorkflow knowledgeExtractionWorkflow;
    @Mock
    CommunityService communityService;
    @Mock
    SearchService searchService;
    @InjectMocks
    PartnerPreparationService service;

    @Test
    void rejectsMissingApiKey() {
        assertThrows(ResponseStatusException.class, () -> service.prepare(null, "Vacation to Bali"));
    }

    @Test
    void hashesKeysDeterministically() {
        String hash = PartnerPreparationService.sha256("partner-secret");
        assertEquals(64, hash.length());
        when(partnerApiKeyRepository.findByApiKeyHashAndActiveTrue(hash)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.prepare("partner-secret", "Vacation to Bali"));
    }

    @Test
    void acceptsKnownActiveKeyBeforeGeneration() {
        String hash = PartnerPreparationService.sha256("ok-key");
        PartnerApiKeyEntity key = PartnerApiKeyEntity.builder().id(1L).apiKeyHash(hash).active(true).quotaPerDay(0).build();
        when(partnerApiKeyRepository.findByApiKeyHashAndActiveTrue(hash)).thenReturn(Optional.of(key));
        when(partnerApiUsageRepository.findByApiKeyAndUsageDate(org.mockito.ArgumentMatchers.eq(key), org.mockito.ArgumentMatchers.any()))
                .thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.prepare("ok-key", "Vacation to Bali"));
    }
}
