package com.goprepared.api.service;

import com.goprepared.api.domain.Journey;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.CardRepository;
import com.goprepared.api.repository.ChecklistItemRepository;
import com.goprepared.api.repository.JourneyRepository;
import com.goprepared.api.repository.SavedCardRepository;
import com.goprepared.api.web.dto.ApiDtos.UserStatsResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserStatsService {

    private final JourneyRepository journeyRepository;
    private final CardRepository cardRepository;
    private final ChecklistItemRepository checklistItemRepository;
    private final SavedCardRepository savedCardRepository;

    @Transactional(readOnly = true)
    public UserStatsResponse stats(User user) {
        List<Journey> journeys = journeyRepository.findByUserOrderByCreatedAtDesc(user);
        int cardsCompleted = 0;
        int checklistDone = 0;
        for (Journey journey : journeys) {
            cardsCompleted += (int) cardRepository.findByJourneyOrderByDisplayOrderAsc(journey).stream()
                    .filter(card -> card.isViewed())
                    .count();
            checklistDone += (int) checklistItemRepository.countByJourneyAndCompletedTrue(journey);
        }
        int savedCards = (int) savedCardRepository.countByUser(user);
        int contributionScore = user.getContributionScore();
        int impactScore = user.getImpactScore() > 0
                ? user.getImpactScore()
                : cardsCompleted * 10 + checklistDone * 5 + journeys.size() * 20 + savedCards * 8 + contributionScore;
        return new UserStatsResponse(
                journeys.size(),
                cardsCompleted,
                checklistDone,
                savedCards,
                contributionScore,
                impactScore,
                user.isVerifiedContributor());
    }
}
