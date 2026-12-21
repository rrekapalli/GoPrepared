package com.goprepared.api.service;

import com.goprepared.api.domain.CommunityInsightEntity;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.CommunityInsightRepository;
import com.goprepared.api.repository.CommunityInsightVoteRepository;
import com.goprepared.api.repository.JourneyRepository;
import com.goprepared.api.web.dto.ApiDtos.CommunityInsightResponse;
import com.goprepared.api.web.dto.ApiDtos.ContributeInsightRequest;
import com.goprepared.api.web.dto.ApiDtos.VoteInsightRequest;
import com.goprepared.api.web.dto.ApiDtos.VoteInsightResponse;
import com.goprepared.api.domain.CommunityInsightVoteEntity;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommunityService {

    private final CommunityInsightRepository communityInsightRepository;
    private final CommunityInsightVoteRepository communityInsightVoteRepository;
    private final JourneyRepository journeyRepository;
    private final ReputationService reputationService;
    private final NotificationService notificationService;
    private final com.goprepared.api.repository.UserPreferencesRepository userPreferencesRepository;
    private final com.goprepared.api.repository.UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<CommunityInsightResponse> listInsights(Long journeyId) {
        List<CommunityInsightEntity> active =
                communityInsightRepository.findByStatusOrderByVotesDesc("ACTIVE");
        if (journeyId == null) {
            return active.stream().map(this::toResponse).toList();
        }

        Journey journey = journeyRepository
                .findById(journeyId)
                .orElseThrow(() -> new EntityNotFoundException("Journey not found"));

        return active.stream()
                .map(insight -> new ScoredInsight(insight, CommunityJourneyMatcher.score(insight, journey)))
                .filter(scored -> scored.score() > 0)
                .sorted(Comparator.comparingInt(ScoredInsight::score)
                        .reversed()
                        .thenComparing((ScoredInsight s) -> s.insight().getVotes(), Comparator.reverseOrder()))
                .map(scored -> toResponse(scored.insight()))
                .toList();
    }

    @Transactional
    public CommunityInsightResponse contribute(User user, ContributeInsightRequest request) {
        Journey journey = null;
        if (request.journeyId() != null) {
            journey = journeyRepository
                    .findById(request.journeyId())
                    .filter(j -> j.getUser().getId().equals(user.getId()))
                    .orElse(null);
        }
        CommunityInsightEntity entity = CommunityInsightEntity.builder()
                .user(user)
                .journey(journey)
                .insightType(request.insightType().toUpperCase())
                .title(request.title())
                .content(request.content())
                .journeyContext(request.journeyContext())
                .severity(request.severity())
                .votes(0)
                .status("ACTIVE")
                .createdAt(Instant.now())
                .build();
        CommunityInsightResponse response = toResponse(communityInsightRepository.save(entity));
        reputationService.recompute(user);
        notifyCommunityAlerts(user, journey, entity.getTitle());
        return response;
    }

    private void notifyCommunityAlerts(User author, Journey journey, String title) {
        for (var prefs : userPreferencesRepository.findByCommunityAlertsTrue()) {
            if (prefs.getUserId().equals(author.getId())) {
                continue;
            }
            userRepository.findById(prefs.getUserId()).ifPresent(recipient -> notificationService.notify(
                    recipient,
                    journey,
                    "COMMUNITY",
                    "New community insight",
                    title));
        }
    }

    @Transactional
    public VoteInsightResponse vote(User user, VoteInsightRequest request) {
        CommunityInsightEntity insight = communityInsightRepository
                .findById(request.insightId())
                .orElseThrow(() -> new EntityNotFoundException("Insight not found"));

        var existing = communityInsightVoteRepository.findByInsightAndUser(insight, user);
        if (existing.isPresent()) {
            CommunityInsightVoteEntity vote = existing.get();
            if (vote.isHelpful() != request.helpful()) {
                if (request.helpful()) {
                    insight.setVotes(insight.getVotes() + 2);
                } else {
                    insight.setVotes(Math.max(0, insight.getVotes() - 2));
                }
                vote.setHelpful(request.helpful());
                communityInsightVoteRepository.save(vote);
            }
        } else {
            communityInsightVoteRepository.save(CommunityInsightVoteEntity.builder()
                    .insight(insight)
                    .user(user)
                    .helpful(request.helpful())
                    .build());
            if (request.helpful()) {
                insight.setVotes(insight.getVotes() + 1);
            } else {
                insight.setVotes(Math.max(0, insight.getVotes() - 1));
            }
        }
        communityInsightRepository.save(insight);
        if (insight.getUser() != null) {
            reputationService.recompute(insight.getUser());
        }
        return new VoteInsightResponse(insight.getId(), insight.getVotes(), request.helpful());
    }

    private CommunityInsightResponse toResponse(CommunityInsightEntity e) {
        return new CommunityInsightResponse(
                e.getId(),
                e.getInsightType(),
                e.getTitle(),
                e.getContent(),
                e.getJourneyContext(),
                e.getSeverity(),
                e.getVotes(),
                e.getConfirmationCount());
    }

    private record ScoredInsight(CommunityInsightEntity insight, int score) {}
}
