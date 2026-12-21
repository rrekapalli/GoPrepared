package com.goprepared.api.ai.workflows;

import com.goprepared.api.ai.dto.AiContracts.UserQueryResponse;
import com.goprepared.api.ai.rag.EmbeddingService;
import com.goprepared.api.ai.rag.StaticContentRetrievalService;
import com.goprepared.api.domain.ContentTemplate;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.repository.KnowledgeNodeRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserQueryWorkflow {

    private final Optional<ChatClient.Builder> chatClientBuilder;
    private final StaticContentRetrievalService staticContent;
    private final EmbeddingService embeddingService;
    private final KnowledgeNodeRepository knowledgeNodeRepository;

    public UserQueryResponse answer(Journey journey, String question) {
        Optional<ContentTemplate> template = staticContent.findBestTemplate(journey.getOriginalQuery());
        String context = template.map(staticContent::buildContextSnippet).orElse(journey.getTitle());
        context = context + graphContext(journey.getOriginalQuery() + " " + question);

        if (chatClientBuilder.isEmpty()) {
            return new UserQueryResponse(
                    "Based on your %s preparation: %s".formatted(journey.getTitle(), question));
        }
        try {
            String prompt = """
                You are GoPrepared assistant. Answer briefly using this context.
                Journey: %s
                Original query: %s
                Context: %s
                Question: %s
                """
                    .formatted(
                            journey.getTitle(),
                            journey.getOriginalQuery(),
                            context,
                            question);

            String answer = CompletableFuture.supplyAsync(
                            () -> chatClientBuilder.get().build().prompt(prompt).call().content())
                    .get(12, TimeUnit.SECONDS);
            return new UserQueryResponse(answer);
        } catch (Exception ex) {
            log.warn("User query AI failed: {}", ex.getMessage());
            return new UserQueryResponse(
                    "I found context for %s. Regarding \"%s\": check your preparation cards for details."
                            .formatted(journey.getTitle(), question));
        }
    }

    private String graphContext(String query) {
        float[] vector = embeddingService.embed(query);
        if (vector == null) {
            return "";
        }
        List<String> names = new ArrayList<>();
        for (EmbeddingService.ScoredId scored : embeddingService.nearest("knowledge_nodes", "id", vector, 4)) {
            knowledgeNodeRepository.findById(scored.id()).ifPresent(node -> names.add(node.getName()));
        }
        return names.isEmpty() ? "" : " Related topics: " + String.join(", ", names) + ".";
    }
}
