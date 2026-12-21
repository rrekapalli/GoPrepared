package com.goprepared.api.service;

import com.goprepared.api.ai.rag.EmbeddingService;
import com.goprepared.api.ai.rag.EmbeddingService.ScoredId;
import com.goprepared.api.ai.rag.StaticContentRetrievalService;
import com.goprepared.api.domain.Card;
import com.goprepared.api.domain.ContentTemplate;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.domain.KnowledgeNodeEntity;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.CardRepository;
import com.goprepared.api.repository.ContentTemplateRepository;
import com.goprepared.api.repository.JourneyRepository;
import com.goprepared.api.repository.KnowledgeNodeRepository;
import com.goprepared.api.web.dto.ApiDtos.RecommendationResponse;
import com.goprepared.api.web.dto.ApiDtos.SearchHitResponse;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final EmbeddingService embeddingService;
    private final StaticContentRetrievalService staticContent;
    private final JourneyRepository journeyRepository;
    private final CardRepository cardRepository;
    private final KnowledgeNodeRepository knowledgeNodeRepository;
    private final ContentTemplateRepository contentTemplateRepository;

    @Transactional
    public void indexJourney(Journey journey, List<Card> cards) {
        embeddingService.store("journeys", "id", journey.getId(), embeddingService.embed(journeyText(journey)));
        for (Card card : cards) {
            embeddingService.store(
                    "cards", "id", card.getId(), embeddingService.embed(card.getTitle() + " " + card.getSummary()));
        }
    }

    @Transactional
    public void indexTemplatesAndNodes() {
        for (ContentTemplate template : contentTemplateRepository.findAll()) {
            float[] vector = embeddingService.embed(template.getTemplateKey() + " " + template.getLocation() + " "
                    + template.getActivity());
            if (vector == null) {
                return;
            }
            embeddingService.store("content_templates", "id", template.getId(), vector);
        }
        for (KnowledgeNodeEntity node : knowledgeNodeRepository.findAll()) {
            float[] vector = embeddingService.embed(node.getName() + " " + node.getDescription());
            if (vector == null) {
                return;
            }
            embeddingService.store("knowledge_nodes", "id", node.getId(), vector);
        }
    }

    @Transactional(readOnly = true)
    public List<SearchHitResponse> search(User user, String query) {
        float[] vector = embeddingService.embed(query);
        Map<String, SearchHitResponse> hits = new LinkedHashMap<>();
        if (vector != null) {
            for (ScoredId scored : embeddingService.nearest("journeys", "id", vector, 8)) {
                journeyRepository.findById(scored.id()).ifPresent(journey -> {
                    if (user == null || journey.getUser().getId().equals(user.getId())) {
                        hits.put(
                                "journey-" + journey.getId(),
                                new SearchHitResponse(
                                        "journey",
                                        journey.getId(),
                                        journey.getTitle(),
                                        journey.getOriginalQuery(),
                                        scored.score()));
                    }
                });
            }
            for (ScoredId scored : embeddingService.nearest("knowledge_nodes", "id", vector, 8)) {
                knowledgeNodeRepository.findById(scored.id()).ifPresent(node -> hits.put(
                        "node-" + node.getId(),
                        new SearchHitResponse("node", node.getId(), node.getName(), node.getDescription(), scored.score())));
            }
            for (ScoredId scored : embeddingService.nearest("content_templates", "id", vector, 8)) {
                contentTemplateRepository.findById(scored.id()).ifPresent(template -> hits.put(
                        "template-" + template.getId(),
                        new SearchHitResponse(
                                "template",
                                template.getId(),
                                template.getTemplateKey(),
                                template.getLocation(),
                                scored.score())));
            }
        }
        if (hits.isEmpty()) {
            return keywordFallback(user, query);
        }
        return new ArrayList<>(hits.values());
    }

    @Transactional(readOnly = true)
    public List<RecommendationResponse> recommendations(Journey journey) {
        final Journey loaded = journeyRepository.findById(journey.getId()).orElse(journey);
        List<RecommendationResponse> recs = new ArrayList<>();
        float[] vector = embeddingService.embed(journeyText(loaded));
        if (vector != null) {
            for (ScoredId scored : embeddingService.nearest("content_templates", "id", vector, 5)) {
                contentTemplateRepository.findById(scored.id()).ifPresent(template -> recs.add(new RecommendationResponse(
                        template.getTemplateKey(),
                        template.getLocation() != null ? template.getLocation() : template.getTemplateKey(),
                        "Related preparation")));
            }
        }
        if (recs.isEmpty()) {
            staticContent.findBestTemplate(loaded.getOriginalQuery()).ifPresent(template -> recs.add(
                    new RecommendationResponse(template.getTemplateKey(), loaded.getOriginalQuery(), "Matching template")));
        }
        knowledgeNodeRepository.findAll().stream()
                .filter(n -> loaded.getJourneyType() != null
                        && n.getMetadata() != null
                        && loaded.getJourneyType().getName().equalsIgnoreCase(String.valueOf(n.getMetadata().get("category"))))
                .limit(3)
                .forEach(n -> recs.add(new RecommendationResponse(n.getName(), n.getName(), "Related topic")));
        return recs;
    }

    private List<SearchHitResponse> keywordFallback(User user, String query) {
        String q = query.toLowerCase(Locale.ROOT);
        List<SearchHitResponse> hits = new ArrayList<>();
        if (user != null) {
            for (Journey journey : journeyRepository.findByUserOrderByCreatedAtDesc(user)) {
                if (contains(journey.getTitle(), q) || contains(journey.getOriginalQuery(), q)) {
                    hits.add(new SearchHitResponse(
                            "journey", journey.getId(), journey.getTitle(), journey.getOriginalQuery(), 0.5));
                }
            }
        }
        staticContent.findBestTemplate(query).ifPresent(template -> hits.add(new SearchHitResponse(
                "template", template.getId(), template.getTemplateKey(), template.getLocation(), 0.4)));
        knowledgeNodeRepository.findAll().stream()
                .filter(n -> contains(n.getName(), q))
                .limit(8)
                .forEach(n -> hits.add(new SearchHitResponse("node", n.getId(), n.getName(), n.getDescription(), 0.4)));
        return hits;
    }

    private boolean contains(String value, String q) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(q);
    }

    private String journeyText(Journey journey) {
        return String.join(
                " ",
                nullToEmpty(journey.getTitle()),
                nullToEmpty(journey.getOriginalQuery()),
                journey.getLocation() != null ? journey.getLocation().getName() : "");
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
