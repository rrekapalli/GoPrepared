package com.goprepared.api.service;

import com.goprepared.api.domain.DevicePushTokenEntity;
import com.goprepared.api.domain.Journey;
import com.goprepared.api.domain.NotificationEntity;
import com.goprepared.api.domain.User;
import com.goprepared.api.domain.UserPreferencesEntity;
import com.goprepared.api.repository.DevicePushTokenRepository;
import com.goprepared.api.repository.NotificationRepository;
import com.goprepared.api.repository.UserPreferencesRepository;
import com.goprepared.api.web.dto.ApiDtos.NotificationResponse;
import com.goprepared.api.web.dto.ApiDtos.PushTokenRequest;
import com.goprepared.api.web.dto.ApiDtos.UpdatePreferencesRequest;
import com.goprepared.api.web.dto.ApiDtos.UserPreferencesResponse;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final UserPreferencesRepository userPreferencesRepository;
    private final NotificationRepository notificationRepository;
    private final DevicePushTokenRepository devicePushTokenRepository;

    @Transactional
    public UserPreferencesResponse getPreferences(User user) {
        return toPrefs(prefs(user));
    }

    @Transactional
    public UserPreferencesResponse updatePreferences(User user, UpdatePreferencesRequest request) {
        UserPreferencesEntity prefs = prefs(user);
        if (request.reminders() != null) prefs.setReminders(request.reminders());
        if (request.checklistUpdates() != null) prefs.setChecklistUpdates(request.checklistUpdates());
        if (request.communityAlerts() != null) prefs.setCommunityAlerts(request.communityAlerts());
        return toPrefs(userPreferencesRepository.save(prefs));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> list(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public NotificationResponse markRead(User user, Long id) {
        NotificationEntity notification = notificationRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("Notification not found");
        }
        notification.setReadAt(Instant.now());
        return toResponse(notificationRepository.save(notification));
    }

    @Transactional
    public void registerPushToken(User user, PushTokenRequest request) {
        devicePushTokenRepository
                .findByUserAndToken(user, request.token())
                .orElseGet(() -> devicePushTokenRepository.save(DevicePushTokenEntity.builder()
                        .user(user)
                        .platform(request.platform())
                        .token(request.token())
                        .build()));
    }

    @Transactional
    public void notify(User user, Journey journey, String kind, String title, String body) {
        UserPreferencesEntity prefs = prefs(user);
        boolean allowed = switch (kind) {
            case "CHECKLIST" -> prefs.isChecklistUpdates();
            case "COMMUNITY" -> prefs.isCommunityAlerts();
            default -> prefs.isReminders();
        };
        if (!allowed) return;
        notificationRepository.save(NotificationEntity.builder()
                .user(user)
                .journey(journey)
                .kind(kind)
                .title(title)
                .body(body)
                .build());
    }

    public UserPreferencesEntity prefs(User user) {
        return userPreferencesRepository
                .findById(user.getId())
                .orElseGet(() -> userPreferencesRepository.save(UserPreferencesEntity.builder()
                        .userId(user.getId())
                        .reminders(true)
                        .checklistUpdates(true)
                        .communityAlerts(false)
                        .build()));
    }

    private UserPreferencesResponse toPrefs(UserPreferencesEntity prefs) {
        return new UserPreferencesResponse(prefs.isReminders(), prefs.isChecklistUpdates(), prefs.isCommunityAlerts());
    }

    private NotificationResponse toResponse(NotificationEntity n) {
        return new NotificationResponse(
                n.getId(),
                n.getJourney() != null ? n.getJourney().getId() : null,
                n.getTitle(),
                n.getBody(),
                n.getKind(),
                n.getReadAt() != null,
                n.getCreatedAt());
    }
}
