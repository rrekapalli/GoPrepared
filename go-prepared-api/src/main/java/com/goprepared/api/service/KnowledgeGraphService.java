package com.goprepared.api.service;

import com.goprepared.api.ai.dto.AiContracts.KnowledgeEdge;
import com.goprepared.api.ai.dto.AiContracts.KnowledgeNode;
import com.goprepared.api.ai.workflows.KnowledgeExtractionWorkflow.ExtractResult;
import com.goprepared.api.domain.KnowledgeEdgeEntity;
import com.goprepared.api.domain.KnowledgeNodeEntity;
import com.goprepared.api.repository.KnowledgeEdgeRepository;
import com.goprepared.api.repository.KnowledgeNodeRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class KnowledgeGraphService {

    private final KnowledgeNodeRepository knowledgeNodeRepository;
    private final KnowledgeEdgeRepository knowledgeEdgeRepository;
    private final com.goprepared.api.ai.rag.EmbeddingService embeddingService;

    @Transactional
    public void upsert(ExtractResult result) {
        if (result == null) return;
        for (KnowledgeNode node : result.nodes()) {
            if (node.name() == null || node.name().isBlank()) continue;
            String type = node.nodeType() == null ? "TOPIC" : node.nodeType();
            KnowledgeNodeEntity entity = knowledgeNodeRepository
                    .findByNodeTypeAndNameIgnoreCase(type, node.name())
                    .orElseGet(() -> knowledgeNodeRepository.save(KnowledgeNodeEntity.builder()
                            .nodeType(type)
                            .name(node.name())
                            .description(node.description())
                            .metadata(node.metadata() == null ? Map.of() : node.metadata())
                            .build()));
            embeddingService.store(
                    "knowledge_nodes",
                    "id",
                    entity.getId(),
                    embeddingService.embed(entity.getName() + " " + (entity.getDescription() == null ? "" : entity.getDescription())));
        }
        for (KnowledgeEdge edge : result.edges()) {
            KnowledgeNodeEntity source = resolveNode(edge.sourceName());
            KnowledgeNodeEntity target = resolveNode(edge.targetName());
            if (source == null || target == null) continue;
            if (knowledgeEdgeRepository.existsBySourceNodeIdAndTargetNodeIdAndRelationshipType(
                    source.getId(), target.getId(), edge.relationshipType())) {
                continue;
            }
            knowledgeEdgeRepository.save(KnowledgeEdgeEntity.builder()
                    .sourceNode(source)
                    .targetNode(target)
                    .relationshipType(edge.relationshipType())
                    .build());
        }
    }

    private KnowledgeNodeEntity resolveNode(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        var matches = knowledgeNodeRepository.findAllByNameIgnoreCase(name);
        return matches.isEmpty() ? null : matches.get(0);
    }
}
