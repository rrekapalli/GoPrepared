package com.goprepared.api.service;

import com.goprepared.api.domain.Card;
import com.goprepared.api.domain.SavedCardEntity;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.CardRepository;
import com.goprepared.api.repository.SavedCardRepository;
import com.goprepared.api.web.dto.ApiDtos.SavedCardResponse;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SavedCardService {

    private final SavedCardRepository savedCardRepository;
    private final CardRepository cardRepository;
    private final JourneyProgressService journeyProgressService;

    @Transactional
    public SavedCardResponse save(User user, Long cardId) {
        Card card = ownedCard(user, cardId);
        SavedCardEntity saved = savedCardRepository
                .findByUserAndCard(user, card)
                .orElseGet(() -> savedCardRepository.save(SavedCardEntity.builder()
                        .user(user)
                        .card(card)
                        .journey(card.getJourney())
                        .build()));
        journeyProgressService.recompute(card.getJourney());
        return toResponse(saved);
    }

    @Transactional
    public void unsave(User user, Long cardId) {
        Card card = ownedCard(user, cardId);
        savedCardRepository.findByUserAndCard(user, card).ifPresent(savedCardRepository::delete);
        journeyProgressService.recompute(card.getJourney());
    }

    @Transactional(readOnly = true)
    public List<SavedCardResponse> list(User user) {
        return savedCardRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isSaved(User user, Card card) {
        return savedCardRepository.existsByUserAndCard(user, card);
    }

    private Card ownedCard(User user, Long cardId) {
        Card card = cardRepository
                .findById(cardId)
                .orElseThrow(() -> new EntityNotFoundException("Card not found"));
        if (!card.getJourney().getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("Card not found");
        }
        return card;
    }

    private SavedCardResponse toResponse(SavedCardEntity saved) {
        Card card = saved.getCard();
        return new SavedCardResponse(
                card.getId(),
                saved.getJourney().getId(),
                card.getTitle(),
                card.getSummary(),
                card.getCategory(),
                saved.getJourney().getTitle());
    }
}
