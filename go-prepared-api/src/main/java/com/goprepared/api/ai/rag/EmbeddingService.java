package com.goprepared.api.ai.rag;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmbeddingService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    @Value("${spring.ai.ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${goprepared.ai.embedding-model:nomic-embed-text}")
    private String embeddingModel;

    public float[] embed(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            String body = objectMapper.writeValueAsString(
                    java.util.Map.of("model", embeddingModel, "prompt", text));
            var factory = new JdkClientHttpRequestFactory();
            factory.setReadTimeout(Duration.ofSeconds(8));
            String response = RestClient.builder()
                    .requestFactory(factory)
                    .build()
                    .post()
                    .uri(ollamaBaseUrl + "/api/embeddings")
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .body(String.class);
            JsonNode embedding = objectMapper.readTree(response).get("embedding");
            if (embedding == null || !embedding.isArray() || embedding.isEmpty()) {
                return null;
            }
            float[] vector = new float[768];
            int n = Math.min(768, embedding.size());
            for (int i = 0; i < n; i++) {
                vector[i] = (float) embedding.get(i).asDouble();
            }
            return vector;
        } catch (Exception ex) {
            log.debug("Embedding unavailable: {}", ex.getMessage());
            return null;
        }
    }

    public void store(String table, String idColumn, long id, float[] vector) {
        if (vector == null) return;
        jdbcTemplate.update(
                "UPDATE " + table + " SET embedding = ?::vector WHERE " + idColumn + " = ?",
                toSqlVector(vector),
                id);
    }

    public List<ScoredId> nearest(String table, String idColumn, float[] vector, int limit) {
        if (vector == null) return List.of();
        try {
            String sql = "SELECT " + idColumn + " AS id, 1 - (embedding <=> ?::vector) AS score FROM " + table
                    + " WHERE embedding IS NOT NULL ORDER BY embedding <=> ?::vector LIMIT ?";
            String literal = toSqlVector(vector);
            return jdbcTemplate.query(
                    sql,
                    (rs, rowNum) -> new ScoredId(rs.getLong("id"), rs.getDouble("score")),
                    literal,
                    literal,
                    limit);
        } catch (Exception ex) {
            log.debug("Vector search unavailable: {}", ex.getMessage());
            return List.of();
        }
    }

    public String toSqlVector(float[] vector) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < vector.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(String.format(Locale.ROOT, "%.6f", vector[i]));
        }
        sb.append(']');
        return sb.toString();
    }

    public record ScoredId(long id, double score) {}
}
