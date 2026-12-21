package com.goprepared.api.service;

import com.goprepared.api.ai.dto.AiContracts.ChecklistItem;
import com.goprepared.api.ai.dto.AiContracts.JourneyClassification;
import com.goprepared.api.ai.dto.AiContracts.PreparationCard;
import com.goprepared.api.ai.workflows.CardGenerationWorkflow;
import com.goprepared.api.ai.workflows.ChecklistGenerationWorkflow;
import com.goprepared.api.ai.workflows.JourneyClassificationWorkflow;
import com.goprepared.api.ai.workflows.KnowledgeExtractionWorkflow;
import com.goprepared.api.domain.PartnerApiKeyEntity;
import com.goprepared.api.domain.PartnerApiUsageEntity;
import com.goprepared.api.repository.PartnerApiKeyRepository;
import com.goprepared.api.repository.PartnerApiUsageRepository;
import com.goprepared.api.web.dto.ApiDtos.CommunityInsightResponse;
import com.goprepared.api.web.dto.ApiDtos.RecommendationResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PartnerPreparationService {

    private final PartnerApiKeyRepository partnerApiKeyRepository;
    private final PartnerApiUsageRepository partnerApiUsageRepository;
    private final JourneyClassificationWorkflow classificationWorkflow;
    private final CardGenerationWorkflow cardGenerationWorkflow;
    private final ChecklistGenerationWorkflow checklistGenerationWorkflow;
    private final KnowledgeExtractionWorkflow knowledgeExtractionWorkflow;
    private final CommunityService communityService;
    private final SearchService searchService;

    @Transactional
    public Map<String, Object> prepare(String apiKey, String query) {
        PartnerApiKeyEntity key = authenticate(apiKey);
        consumeQuota(key);
        JourneyClassification classification = classificationWorkflow.classify(query);
        List<PreparationCard> cards = cardGenerationWorkflow.generate(classification, query);
        List<ChecklistItem> checklist = checklistGenerationWorkflow.generate(classification, query);
        var graph = knowledgeExtractionWorkflow.extract(classification, cards);
        List<CommunityInsightResponse> insights = communityService.listInsights(null).stream()
                .limit(8)
                .toList();
        List<String> warnings = insights.stream()
                .filter(i -> "WARNING".equalsIgnoreCase(i.insightType()))
                .map(CommunityInsightResponse::title)
                .toList();
        List<RecommendationResponse> recommendations = searchService.search(null, query).stream()
                .limit(5)
                .map(hit -> new RecommendationResponse(hit.title(), hit.title(), hit.kind()))
                .toList();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("classification", classification);
        payload.put("cards", cards);
        payload.put("checklist", checklist);
        payload.put("knowledgeTopics", graph.nodes());
        payload.put("communityInsights", insights);
        payload.put("warnings", warnings);
        payload.put("recommendations", recommendations);
        payload.put("graph", Map.of("nodes", graph.nodes(), "edges", graph.edges()));
        return payload;
    }

    private PartnerApiKeyEntity authenticate(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing API key");
        }
        return partnerApiKeyRepository
                .findByApiKeyHashAndActiveTrue(sha256(apiKey))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid API key"));
    }

    private void consumeQuota(PartnerApiKeyEntity key) {
        LocalDate today = LocalDate.now();
        PartnerApiUsageEntity usage = partnerApiUsageRepository
                .findByApiKeyAndUsageDate(key, today)
                .orElseGet(() -> PartnerApiUsageEntity.builder()
                        .apiKey(key)
                        .usageDate(today)
                        .requestCount(0)
                        .build());
        if (usage.getRequestCount() >= key.getQuotaPerDay()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Daily quota exceeded");
        }
        usage.setRequestCount(usage.getRequestCount() + 1);
        partnerApiUsageRepository.save(usage);
    }

    public static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }
}
