package com.goprepared.api.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.when;

import com.goprepared.api.ai.rag.EmbeddingService;
import com.goprepared.api.ai.rag.StaticContentRetrievalService;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.CardRepository;
import com.goprepared.api.repository.ContentTemplateRepository;
import com.goprepared.api.repository.JourneyRepository;
import com.goprepared.api.repository.KnowledgeNodeRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SearchServiceFallbackTest {

    @Mock
    EmbeddingService embeddingService;
    @Mock
    StaticContentRetrievalService staticContent;
    @Mock
    JourneyRepository journeyRepository;
    @Mock
    CardRepository cardRepository;
    @Mock
    KnowledgeNodeRepository knowledgeNodeRepository;
    @Mock
    ContentTemplateRepository contentTemplateRepository;
    @InjectMocks
    SearchService service;

    @Test
    void fallsBackToKeywordMatchWhenEmbeddingsUnavailable() {
        User user = User.builder().id(1L).build();
        Journey journey = Journey.builder().id(9L).user(user).title("Bali Vacation").originalQuery("Vacation to Bali").build();
        when(embeddingService.embed("bali")).thenReturn(null);
        when(journeyRepository.findByUserOrderByCreatedAtDesc(user)).thenReturn(List.of(journey));
        when(staticContent.findBestTemplate("bali")).thenReturn(Optional.empty());
        when(knowledgeNodeRepository.findAll()).thenReturn(List.of());

        var hits = service.search(user, "bali");
        assertFalse(hits.isEmpty());
    }
}
