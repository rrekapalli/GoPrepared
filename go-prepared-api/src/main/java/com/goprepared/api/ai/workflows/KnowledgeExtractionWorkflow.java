package com.goprepared.api.ai.workflows;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.goprepared.api.ai.dto.AiContracts.JourneyClassification;
import com.goprepared.api.ai.dto.AiContracts.KnowledgeEdge;
import com.goprepared.api.ai.dto.AiContracts.KnowledgeNode;
import com.goprepared.api.ai.dto.AiContracts.PreparationCard;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class KnowledgeExtractionWorkflow {
    public record ExtractResult(List<KnowledgeNode> nodes, List<KnowledgeEdge> edges) {}

    private final Optional<ChatClient.Builder> chatClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${goprepared.ai.fallback-to-static:true}")
    private boolean fallbackToStatic;

    public ExtractResult extract(JourneyClassification classification, List<PreparationCard> cards) {
        ExtractResult fallback = heuristic(classification, cards);
        if (chatClientBuilder.isEmpty() || fallbackToStatic) {
            return fallback;
        }
        try {
            String prompt = """
                Extract knowledge graph nodes and edges as JSON:
                {"nodes":[{"nodeType","name","description"}],"edges":[{"sourceName","targetName","relationshipType"}]}
                Journey type %s subtype %s activity %s location %s title %s
                Card titles: %s
                Node types: JOURNEY_TYPE, JOURNEY_SUBTYPE, ACTIVITY, LOCATION, TOPIC
                Edge types: HAS_SUBTYPE, HAS_ACTIVITY, LOCATED_IN, RELATED_TO, REQUIRES
                """
                    .formatted(
                            classification.journeyType(),
                            classification.journeySubtype(),
                            classification.activity(),
                            classification.location(),
                            classification.title(),
                            cards.stream().map(PreparationCard::title).toList());
            String response = chatClientBuilder.get().build().prompt(prompt).call().content();
            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(response, Map.class);
            List<KnowledgeNode> nodes = objectMapper.convertValue(
                    parsed.get("nodes"),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, KnowledgeNode.class));
            List<KnowledgeEdge> edges = objectMapper.convertValue(
                    parsed.get("edges"),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, KnowledgeEdge.class));
            if (nodes == null || nodes.isEmpty()) {
                return fallback;
            }
            return new ExtractResult(nodes, edges == null ? List.of() : edges);
        } catch (Exception ex) {
            log.warn("Knowledge extraction AI failed: {}", ex.getMessage());
            return fallback;
        }
    }

    private ExtractResult heuristic(JourneyClassification classification, List<PreparationCard> cards) {
        List<KnowledgeNode> nodes = new ArrayList<>();
        List<KnowledgeEdge> edges = new ArrayList<>();
        addNode(nodes, "JOURNEY_TYPE", classification.journeyType(), classification.journeyType());
        addNode(nodes, "JOURNEY_SUBTYPE", classification.journeySubtype(), classification.journeySubtype());
        addNode(nodes, "ACTIVITY", classification.activity(), classification.activity());
        addNode(nodes, "LOCATION", classification.location(), classification.location());
        if (notBlank(classification.journeyType()) && notBlank(classification.journeySubtype())) {
            edges.add(new KnowledgeEdge(classification.journeyType(), classification.journeySubtype(), "HAS_SUBTYPE"));
        }
        if (notBlank(classification.journeySubtype()) && notBlank(classification.activity())) {
            edges.add(new KnowledgeEdge(classification.journeySubtype(), classification.activity(), "HAS_ACTIVITY"));
        }
        if (notBlank(classification.activity()) && notBlank(classification.location())) {
            edges.add(new KnowledgeEdge(classification.activity(), classification.location(), "LOCATED_IN"));
        }
        String anchor = notBlank(classification.location())
                ? classification.location()
                : (notBlank(classification.activity()) ? classification.activity() : classification.title());
        for (PreparationCard card : cards) {
            addNode(nodes, "TOPIC", card.title(), card.summary());
            if (notBlank(anchor) && notBlank(card.title())) {
                edges.add(new KnowledgeEdge(anchor, card.title(), "REQUIRES"));
            }
        }
        return new ExtractResult(nodes, edges);
    }

    private void addNode(List<KnowledgeNode> nodes, String type, String name, String description) {
        if (!notBlank(name)) return;
        nodes.add(new KnowledgeNode(type, name, description, Map.of("category", type)));
    }

    private boolean notBlank(String value) {
        return value != null && !value.isBlank();
    }
}
