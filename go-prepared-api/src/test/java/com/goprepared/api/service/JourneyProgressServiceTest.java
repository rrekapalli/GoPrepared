package com.goprepared.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.goprepared.api.domain.Card;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.repository.CardRepository;
import com.goprepared.api.repository.ChecklistItemRepository;
import com.goprepared.api.repository.JourneyRepository;
import com.goprepared.api.repository.SavedCardRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JourneyProgressServiceTest {

    @Mock
    JourneyRepository journeyRepository;
    @Mock
    CardRepository cardRepository;
    @Mock
    ChecklistItemRepository checklistItemRepository;
    @Mock
    SavedCardRepository savedCardRepository;

    JourneyProgressService service;
    Journey journey;

    @BeforeEach
    void setUp() {
        service = new JourneyProgressService(
                journeyRepository, cardRepository, checklistItemRepository, savedCardRepository);
        journey = Journey.builder().id(1L).originalQuery("Bali").progressPercent(0).build();
    }

    @Test
    void averagesCardsChecklistAndSavedPercents() {
        when(cardRepository.findByJourneyOrderByDisplayOrderAsc(journey))
                .thenReturn(List.of(
                        Card.builder().viewed(true).build(),
                        Card.builder().viewed(true).build(),
                        Card.builder().viewed(false).build(),
                        Card.builder().viewed(false).build()));
        when(checklistItemRepository.countByJourney(journey)).thenReturn(4L);
        when(checklistItemRepository.countByJourneyAndCompletedTrue(journey)).thenReturn(2L);
        when(savedCardRepository.countByJourney(journey)).thenReturn(1L);

        // cards 50, checklist 50, saved 25 -> average 41
        assertEquals(41, service.compute(journey));
    }

    @Test
    void returnsZeroWhenNothingToMeasure() {
        when(cardRepository.findByJourneyOrderByDisplayOrderAsc(journey)).thenReturn(List.of());
        when(checklistItemRepository.countByJourney(journey)).thenReturn(0L);
        assertEquals(0, service.compute(journey));
    }
}
