package com.goprepared.api.web;

import com.goprepared.api.domain.User;
import com.goprepared.api.service.SearchService;
import com.goprepared.api.web.dto.ApiDtos.RecommendationResponse;
import com.goprepared.api.web.dto.ApiDtos.SearchHitResponse;
import com.goprepared.api.web.support.SecuritySupport;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;
    private final com.goprepared.api.repository.JourneyRepository journeyRepository;

    @GetMapping("/api/v1/search")
    public List<SearchHitResponse> search(@AuthenticationPrincipal User user, @RequestParam String q) {
        return searchService.search(SecuritySupport.requireUser(user), q);
    }

    @GetMapping("/api/v1/knowledge/search")
    public List<SearchHitResponse> knowledgeSearch(@RequestParam String q) {
        return searchService.search(null, q);
    }

    @GetMapping("/api/v1/journeys/{id}/recommendations")
    public List<RecommendationResponse> recommendations(@AuthenticationPrincipal User user, @PathVariable Long id) {
        var journey = journeyRepository
                .findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException("Journey not found"));
        if (!journey.getUser().getId().equals(SecuritySupport.requireUser(user).getId())) {
            throw new jakarta.persistence.EntityNotFoundException("Journey not found");
        }
        return searchService.recommendations(journey);
    }
}
