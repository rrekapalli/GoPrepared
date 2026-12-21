package com.goprepared.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.goprepared.api.domain.CommunityInsightEntity;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.CommunityInsightConfirmationRepository;
import com.goprepared.api.repository.CommunityInsightRepository;
import com.goprepared.api.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReputationServiceTest {

    @Mock
    CommunityInsightRepository insightRepository;
    @Mock
    CommunityInsightConfirmationRepository confirmationRepository;
    @Mock
    UserRepository userRepository;
    @InjectMocks
    ReputationService service;

    @Test
    void confirmIncrementsCount() {
        User user = User.builder().id(2L).build();
        User author = User.builder().id(3L).build();
        CommunityInsightEntity insight = CommunityInsightEntity.builder()
                .id(5L)
                .user(author)
                .title("Tip")
                .content("Body")
                .insightType("TIP")
                .confirmationCount(0)
                .votes(2)
                .build();
        when(insightRepository.findById(5L)).thenReturn(Optional.of(insight));
        when(confirmationRepository.findByInsightAndUser(insight, user)).thenReturn(Optional.empty());
        when(confirmationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(confirmationRepository.countByInsight(insight)).thenReturn(1L);
        when(insightRepository.findByUser(author)).thenReturn(List.of(insight));

        var response = service.confirm(user, 5L);
        assertEquals(1, response.confirmationCount());
    }
}
