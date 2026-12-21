package com.goprepared.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.goprepared.api.domain.Card;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.domain.SavedCardEntity;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.CardRepository;
import com.goprepared.api.repository.SavedCardRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SavedCardServiceTest {

    @Mock
    SavedCardRepository savedCardRepository;
    @Mock
    CardRepository cardRepository;
    @Mock
    JourneyProgressService journeyProgressService;
    @InjectMocks
    SavedCardService service;

    @Test
    void savePersistsAndRecomputesProgress() {
        User user = User.builder().id(7L).email("a@b.c").build();
        Journey journey = Journey.builder().id(3L).user(user).title("Bali").build();
        Card card = Card.builder().id(11L).journey(journey).title("Travel Info").summary("s").category("Travel").build();
        when(cardRepository.findById(11L)).thenReturn(Optional.of(card));
        when(savedCardRepository.findByUserAndCard(user, card)).thenReturn(Optional.empty());
        when(savedCardRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var response = service.save(user, 11L);

        assertEquals(11L, response.cardId());
        verify(journeyProgressService).recompute(journey);
    }
}
