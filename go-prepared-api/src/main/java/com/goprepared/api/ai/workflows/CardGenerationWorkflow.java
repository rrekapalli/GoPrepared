package com.goprepared.api.ai.workflows;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.goprepared.api.ai.dto.AiContracts.GenerateCardsResponse;
import com.goprepared.api.ai.dto.AiContracts.JourneyClassification;
import com.goprepared.api.ai.dto.AiContracts.PreparationCard;
import com.goprepared.api.ai.rag.StaticContentRetrievalService;
import com.goprepared.api.domain.ContentTemplate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardGenerationWorkflow {

    private final Optional<ChatClient.Builder> chatClientBuilder;
    private final StaticContentRetrievalService staticContent;
    private final ObjectMapper objectMapper;

    @Value("${goprepared.ai.fallback-to-static:true}")
    private boolean fallbackToStatic;

    public List<PreparationCard> generate(JourneyClassification classification, String originalQuery) {
        Optional<ContentTemplate> template = staticContent.findBestTemplate(originalQuery);
        if (fallbackToStatic && template.isPresent()) {
            List<PreparationCard> cards = staticContent.cardsFromTemplate(template.get());
            if (!cards.isEmpty()) {
                return padDeck(cards, classification);
            }
        }
        return generateWithAi(classification, template.orElse(null));
    }

    private List<PreparationCard> generateWithAi(JourneyClassification classification, ContentTemplate template) {
        if (chatClientBuilder.isEmpty()) {
            return template != null
                    ? padDeck(staticContent.cardsFromTemplate(template), classification)
                    : padDeck(List.of(), classification);
        }
        try {
            String context = template != null ? staticContent.buildContextSnippet(template) : "";
            String prompt = """
                Generate 8 to 15 preparation cards as JSON array under key "cards".
                Each card: title, summary, category, icon, displayOrder.
                Journey: %s / %s / %s
                Context: %s
                Respond with JSON only: {"cards":[...]}
                """
                    .formatted(
                            classification.journeyType(),
                            classification.journeySubtype(),
                            classification.location(),
                            context);

            String response = chatClientBuilder.get().build().prompt(prompt).call().content();
            GenerateCardsResponse parsed = objectMapper.readValue(response, GenerateCardsResponse.class);
            return padDeck(parsed.cards() == null ? List.of() : parsed.cards(), classification);
        } catch (Exception ex) {
            log.warn("AI card generation failed: {}", ex.getMessage());
            if (template != null) {
                return padDeck(staticContent.cardsFromTemplate(template), classification);
            }
            return padDeck(List.of(), classification);
        }
    }

    private List<PreparationCard> padDeck(List<PreparationCard> cards, JourneyClassification classification) {
        List<PreparationCard> deck = new java.util.ArrayList<>(cards);
        String[] extras = {
            "Timeline and deadlines",
            "Documents and bookings",
            "Budget and payments",
            "Health and safety",
            "Local rules and etiquette",
            "Packing and gear",
            "On-the-day plan",
            "Backup options"
        };
        int order = deck.size();
        for (String title : extras) {
            if (deck.size() >= 8) {
                break;
            }
            boolean exists = deck.stream().anyMatch(c -> c.title() != null && c.title().equalsIgnoreCase(title));
            if (exists) {
                continue;
            }
            deck.add(new PreparationCard(
                    title,
                    "Key preparation notes for " + classification.title() + ".",
                    "Preparation",
                    "checklist",
                    order++,
                    null));
        }
        return deck;
    }
}
