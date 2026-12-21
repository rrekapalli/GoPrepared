package com.goprepared.api.service;

import com.goprepared.api.ai.dto.AiContracts.UserQueryResponse;
import com.goprepared.api.ai.workflows.UserQueryWorkflow;
import com.goprepared.api.domain.AiConversationEntity;
import com.goprepared.api.domain.AiConversationMessageEntity;
import com.goprepared.api.domain.Card;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.AiConversationMessageRepository;
import com.goprepared.api.repository.AiConversationRepository;
import com.goprepared.api.repository.CardRepository;
import com.goprepared.api.repository.JourneyRepository;
import com.goprepared.api.web.dto.ApiDtos.ChatRequest;
import com.goprepared.api.web.dto.ApiDtos.ChatResponse;
import com.goprepared.api.web.dto.ApiDtos.ConversationDetailResponse;
import com.goprepared.api.web.dto.ApiDtos.ConversationMessageResponse;
import com.goprepared.api.web.dto.ApiDtos.ConversationSummaryResponse;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final AiConversationRepository conversationRepository;
    private final AiConversationMessageRepository messageRepository;
    private final JourneyRepository journeyRepository;
    private final CardRepository cardRepository;
    private final UserQueryWorkflow userQueryWorkflow;

    @Transactional
    public ChatResponse chat(User user, ChatRequest request) {
        if (request.message() == null || request.message().isBlank()) {
            throw new IllegalArgumentException("message is required");
        }
        AiConversationEntity conversation = resolveConversation(user, request);
        Journey journey = conversation.getJourney();
        if (journey == null) {
            throw new IllegalArgumentException("Chat must be scoped to a journey or card");
        }
        String question = request.message();
        if (conversation.getCard() != null) {
            question = "About the preparation card '%s': %s"
                    .formatted(conversation.getCard().getTitle(), request.message());
        }
        messageRepository.save(AiConversationMessageEntity.builder()
                .conversation(conversation)
                .role("user")
                .content(request.message())
                .build());
        UserQueryResponse answer = userQueryWorkflow.answer(journey, question);
        messageRepository.save(AiConversationMessageEntity.builder()
                .conversation(conversation)
                .role("assistant")
                .content(answer.answer())
                .build());
        conversation.setUpdatedAt(Instant.now());
        conversationRepository.save(conversation);
        return new ChatResponse(conversation.getId(), answer.answer());
    }

    @Transactional(readOnly = true)
    public List<ConversationSummaryResponse> list(User user) {
        return conversationRepository.findByUserOrderByUpdatedAtDesc(user).stream()
                .map(c -> new ConversationSummaryResponse(
                        c.getId(),
                        c.getTitle(),
                        c.getJourney() != null ? c.getJourney().getId() : null,
                        c.getCard() != null ? c.getCard().getId() : null,
                        c.getUpdatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ConversationDetailResponse get(User user, Long id) {
        AiConversationEntity conversation = owned(user, id);
        List<ConversationMessageResponse> messages =
                messageRepository.findByConversationOrderByCreatedAtAsc(conversation).stream()
                        .map(m -> new ConversationMessageResponse(m.getRole(), m.getContent(), m.getCreatedAt()))
                        .toList();
        return new ConversationDetailResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getJourney() != null ? conversation.getJourney().getId() : null,
                conversation.getCard() != null ? conversation.getCard().getId() : null,
                messages);
    }

    private AiConversationEntity resolveConversation(User user, ChatRequest request) {
        if (request.conversationId() != null) {
            return owned(user, request.conversationId());
        }
        Journey journey = null;
        Card card = null;
        if (request.cardId() != null) {
            card = cardRepository
                    .findById(request.cardId())
                    .orElseThrow(() -> new EntityNotFoundException("Card not found"));
            if (!card.getJourney().getUser().getId().equals(user.getId())) {
                throw new EntityNotFoundException("Card not found");
            }
            journey = card.getJourney();
        } else if (request.journeyId() != null) {
            journey = journeyRepository
                    .findById(request.journeyId())
                    .orElseThrow(() -> new EntityNotFoundException("Journey not found"));
            if (!journey.getUser().getId().equals(user.getId())) {
                throw new EntityNotFoundException("Journey not found");
            }
        }
        String title = card != null ? card.getTitle() : (journey != null ? journey.getTitle() : "Preparation chat");
        return conversationRepository.save(AiConversationEntity.builder()
                .user(user)
                .journey(journey)
                .card(card)
                .title(title)
                .build());
    }

    private AiConversationEntity owned(User user, Long id) {
        AiConversationEntity conversation = conversationRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Conversation not found"));
        if (!conversation.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("Conversation not found");
        }
        return conversation;
    }
}
