package com.goprepared.api.service;

import com.goprepared.api.domain.CommunityInsightConfirmationEntity;
import com.goprepared.api.domain.CommunityInsightEntity;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.CommunityInsightConfirmationRepository;
import com.goprepared.api.repository.CommunityInsightRepository;
import com.goprepared.api.repository.UserRepository;
import com.goprepared.api.web.dto.ApiDtos.ConfirmInsightResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReputationService {

    private final CommunityInsightRepository communityInsightRepository;
    private final CommunityInsightConfirmationRepository confirmationRepository;
    private final UserRepository userRepository;

    @Transactional
    public ConfirmInsightResponse confirm(User user, Long insightId) {
        CommunityInsightEntity insight = communityInsightRepository
                .findById(insightId)
                .orElseThrow(() -> new EntityNotFoundException("Insight not found"));
        if (confirmationRepository.findByInsightAndUser(insight, user).isEmpty()) {
            confirmationRepository.save(CommunityInsightConfirmationEntity.builder()
                    .insight(insight)
                    .user(user)
                    .build());
            insight.setConfirmationCount((int) confirmationRepository.countByInsight(insight));
            communityInsightRepository.save(insight);
            if (insight.getUser() != null) {
                recompute(insight.getUser());
            }
        }
        return new ConfirmInsightResponse(insight.getId(), insight.getConfirmationCount(), true);
    }

    @Transactional
    public void recompute(User contributor) {
        var insights = communityInsightRepository.findByUser(contributor);
        int contribution = insights.size() * 10;
        int impact = insights.stream().mapToInt(i -> i.getVotes() * 3 + i.getConfirmationCount() * 5).sum();
        contributor.setContributionScore(contribution);
        contributor.setImpactScore(impact);
        contributor.setVerifiedContributor(contribution >= 30 && impact >= 20);
        userRepository.save(contributor);
    }
}
