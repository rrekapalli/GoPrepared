package com.goprepared.api.service;

import com.goprepared.api.domain.Card;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.repository.CardRepository;
import com.goprepared.api.repository.ChecklistItemRepository;
import com.goprepared.api.repository.JourneyRepository;
import com.goprepared.api.repository.SavedCardRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class JourneyProgressService {

    private final JourneyRepository journeyRepository;
    private final CardRepository cardRepository;
    private final ChecklistItemRepository checklistItemRepository;
    private final SavedCardRepository savedCardRepository;

    @Transactional
    public int recompute(Journey journey) {
        int percent = compute(journey);
        journey.setProgressPercent(percent);
        journeyRepository.save(journey);
        return percent;
    }

    @Transactional(readOnly = true)
    public int compute(Journey journey) {
        List<Card> cards = cardRepository.findByJourneyOrderByDisplayOrderAsc(journey);
        int cardsViewedPercent = cards.isEmpty()
                ? 0
                : (int) (cards.stream().filter(Card::isViewed).count() * 100 / cards.size());

        long checklistTotal = checklistItemRepository.countByJourney(journey);
        int checklistPercent = checklistTotal == 0
                ? 0
                : (int) (checklistItemRepository.countByJourneyAndCompletedTrue(journey) * 100 / checklistTotal);

        int savedPercent = cards.isEmpty()
                ? 0
                : (int) (savedCardRepository.countByJourney(journey) * 100 / cards.size());

        int signals = 0;
        int sum = 0;
        if (!cards.isEmpty()) {
            sum += cardsViewedPercent;
            signals++;
            sum += savedPercent;
            signals++;
        }
        if (checklistTotal > 0) {
            sum += checklistPercent;
            signals++;
        }
        return signals == 0 ? 0 : Math.min(100, sum / signals);
    }
}
