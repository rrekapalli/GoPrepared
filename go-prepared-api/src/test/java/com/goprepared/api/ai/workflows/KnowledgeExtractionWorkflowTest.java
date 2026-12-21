package com.goprepared.api.ai.workflows;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.goprepared.api.ai.dto.AiContracts.JourneyClassification;
import com.goprepared.api.ai.dto.AiContracts.PreparationCard;
import com.goprepared.api.domain.KnowledgeNodeEntity;
import com.goprepared.api.repository.KnowledgeEdgeRepository;
import com.goprepared.api.repository.KnowledgeNodeRepository;
import com.goprepared.api.service.KnowledgeGraphService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;

@ExtendWith(MockitoExtension.class)
class KnowledgeExtractionWorkflowTest {

    @Mock
    KnowledgeNodeRepository nodeRepository;
    @Mock
    KnowledgeEdgeRepository edgeRepository;
    @Mock
    com.goprepared.api.ai.rag.EmbeddingService embeddingService;

    @Test
    void heuristicExtractsNodesAndUpsertsGraph() {
        KnowledgeExtractionWorkflow workflow =
                new KnowledgeExtractionWorkflow(Optional.<ChatClient.Builder>empty(), new ObjectMapper());
        var classification = new JourneyClassification("Travel", "Vacation", "Vacation", "Bali", "Vacation to Bali", 0.9);
        var cards = List.of(new PreparationCard("Travel Info", "Customs", "Travel Info", "info", 1, null));

        var result = workflow.extract(classification, cards);
        assertFalse(result.nodes().isEmpty());

        when(nodeRepository.findByNodeTypeAndNameIgnoreCase(any(), any())).thenReturn(Optional.empty());
        when(nodeRepository.save(any())).thenAnswer(inv -> {
            KnowledgeNodeEntity entity = inv.getArgument(0);
            entity.setId(1L);
            return entity;
        });
        when(nodeRepository.findAllByNameIgnoreCase(any())).thenReturn(List.of(
                KnowledgeNodeEntity.builder().id(1L).name("Bali").nodeType("LOCATION").build()));

        new KnowledgeGraphService(nodeRepository, edgeRepository, embeddingService).upsert(result);
        verify(nodeRepository, org.mockito.Mockito.atLeastOnce()).save(any());
    }
}
