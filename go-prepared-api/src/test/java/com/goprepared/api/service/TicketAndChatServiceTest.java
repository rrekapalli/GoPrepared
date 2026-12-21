package com.goprepared.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.goprepared.api.ai.dto.AiContracts.UserQueryResponse;
import com.goprepared.api.ai.workflows.UserQueryWorkflow;
import com.goprepared.api.domain.AiConversationEntity;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.domain.TicketEntity;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.AiConversationMessageRepository;
import com.goprepared.api.repository.AiConversationRepository;
import com.goprepared.api.repository.CardRepository;
import com.goprepared.api.repository.JourneyRepository;
import com.goprepared.api.repository.TicketCommentRepository;
import com.goprepared.api.repository.TicketRepository;
import com.goprepared.api.web.dto.ApiDtos.ChatRequest;
import com.goprepared.api.web.dto.ApiDtos.CreateTicketRequest;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TicketAndChatServiceTest {

    @Mock
    TicketRepository ticketRepository;
    @Mock
    TicketCommentRepository ticketCommentRepository;
    @InjectMocks
    TicketService ticketService;

    @Mock
    AiConversationRepository conversationRepository;
    @Mock
    AiConversationMessageRepository messageRepository;
    @Mock
    JourneyRepository journeyRepository;
    @Mock
    CardRepository cardRepository;
    @Mock
    UserQueryWorkflow userQueryWorkflow;
    @InjectMocks
    ChatService chatService;

    @Test
    void createsTicketForUser() {
        User user = User.builder().id(1L).name("Ada").build();
        when(ticketRepository.save(any())).thenAnswer(inv -> {
            TicketEntity ticket = inv.getArgument(0);
            ticket.setId(44L);
            return ticket;
        });
        var created = ticketService.create(user, new CreateTicketRequest("Help", "Need assistance", "GENERAL", "NORMAL"));
        assertEquals("Help", created.subject());
        assertEquals(44L, created.id());
    }

    @Test
    void chatRequiresJourneyScope() {
        User user = User.builder().id(1L).build();
        when(conversationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        assertThrows(IllegalArgumentException.class, () -> chatService.chat(user, new ChatRequest("Hi", null, null, null)));
    }

    @Test
    void chatAnswersScopedJourney() {
        User user = User.builder().id(1L).build();
        Journey journey = Journey.builder().id(8L).user(user).title("Bali").build();
        when(journeyRepository.findById(8L)).thenReturn(Optional.of(journey));
        when(conversationRepository.save(any())).thenAnswer(inv -> {
            AiConversationEntity c = inv.getArgument(0);
            c.setId(12L);
            return c;
        });
        when(messageRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(userQueryWorkflow.answer(journey, "What to pack?")).thenReturn(new UserQueryResponse("Pack light layers"));

        var response = chatService.chat(user, new ChatRequest("What to pack?", 8L, null, null));
        assertEquals(12L, response.conversationId());
        assertEquals("Pack light layers", response.answer());
    }
}
