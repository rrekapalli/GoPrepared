package com.goprepared.api.ai.workflows;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.goprepared.api.ai.dto.AiContracts.ChecklistItem;
import com.goprepared.api.ai.dto.AiContracts.JourneyClassification;
import com.goprepared.api.ai.rag.StaticContentRetrievalService;
import com.goprepared.api.domain.ContentTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
public class ChecklistGenerationWorkflow {

    private final Optional<ChatClient.Builder> chatClientBuilder;
    private final StaticContentRetrievalService staticContent;
    private final ObjectMapper objectMapper;

    @Value("${goprepared.ai.fallback-to-static:true}")
    private boolean fallbackToStatic;

    public List<ChecklistItem> generate(JourneyClassification classification) {
        return generate(classification, classification.title());
    }

    public List<ChecklistItem> generate(JourneyClassification classification, String originalQuery) {
        Optional<ContentTemplate> template = staticContent.findBestTemplate(
                originalQuery != null && !originalQuery.isBlank() ? originalQuery : classification.title());
        if (template.isPresent()) {
            List<ChecklistItem> fromTemplate = staticContent.checklistFromTemplate(template.get());
            if (!fromTemplate.isEmpty()) {
                return fromTemplate;
            }
        }
        List<ChecklistItem> ai = generateWithAi(classification, template.orElse(null));
        if (!ai.isEmpty()) {
            return ai;
        }
        return ruleBased(classification);
    }

    private List<ChecklistItem> generateWithAi(JourneyClassification classification, ContentTemplate template) {
        if (chatClientBuilder.isEmpty() || fallbackToStatic && template != null) {
            return List.of();
        }
        try {
            String prompt = """
                Generate a preparation checklist as JSON: {"items":[{"title","description","category","displayOrder","completed":false}]}
                Journey: %s / %s / %s / %s
                Include 8-12 practical items.
                """
                    .formatted(
                            classification.journeyType(),
                            classification.journeySubtype(),
                            classification.activity(),
                            classification.location());
            String response = chatClientBuilder.get().build().prompt(prompt).call().content();
            @SuppressWarnings("unchecked")
            Map<String, Object> parsed = objectMapper.readValue(response, Map.class);
            Object items = parsed.get("items");
            if (items == null) {
                return List.of();
            }
            return objectMapper.convertValue(items, objectMapper.getTypeFactory()
                    .constructCollectionType(List.class, ChecklistItem.class));
        } catch (Exception ex) {
            log.warn("AI checklist generation failed: {}", ex.getMessage());
            return List.of();
        }
    }

    private List<ChecklistItem> ruleBased(JourneyClassification classification) {
        String q = classification.title().toLowerCase(Locale.ROOT);
        if (q.contains("bali") || q.contains("vacation")) {
            return baliChecklist();
        }
        if (q.contains("10k") || q.contains("vizag") || q.contains("run")) {
            return raceChecklist();
        }
        if (q.contains("angiogram")) {
            return medicalChecklist();
        }
        return genericChecklist(classification.title());
    }

    private List<ChecklistItem> baliChecklist() {
        List<ChecklistItem> items = new ArrayList<>();
        items.add(item("Lightweight cotton shirts", "Breathable tops for humidity", "Clothing", 0));
        items.add(item("Swimwear", "For beach days", "Clothing", 1));
        items.add(item("Sarong for temples", "Required at many sacred sites", "Clothing", 2));
        items.add(item("Sunscreen (SPF 50+)", "Strong tropical sun protection", "Health & Safety", 3));
        items.add(item("Insect repellent", "Dengue prevention in wet season", "Health & Safety", 4));
        items.add(item("Personal first aid kit", "Basics for minor injuries", "Health & Safety", 5));
        items.add(item("Digital copy of passport", "Store in secure cloud folder", "Documents", 6));
        items.add(item("Booking confirmations", "Hotels, flights, activities", "Documents", 7));
        return items;
    }

    private List<ChecklistItem> raceChecklist() {
        return List.of(
                item("Running bib and timing chip", "Pick up at expo", "Race Day", 0),
                item("Hydration plan", "Electrolytes for humid coastal run", "Nutrition", 1),
                item("Post-race recovery kit", "Change of clothes and sandals", "Recovery", 2));
    }

    private List<ChecklistItem> medicalChecklist() {
        return List.of(
                item("Fast from midnight", "Per hospital instructions", "Pre-Procedure", 0),
                item("List of current medications", "Share with care team", "Documents", 1),
                item("Comfortable recovery clothing", "Loose fit for procedure site", "Recovery", 2));
    }

    private List<ChecklistItem> genericChecklist(String title) {
        return List.of(
                item("Review official guidance", "Check authoritative sources", "General", 0),
                item("Gather required documents", "For " + title, "Documents", 1),
                item("Set reminders", "Key dates and deadlines", "Planning", 2));
    }

    private ChecklistItem item(String title, String description, String category, int order) {
        return new ChecklistItem(title, description, category, order, false);
    }
}
