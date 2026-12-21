package com.goprepared.api.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.goprepared.api.domain.User;
import com.goprepared.api.domain.UserPreferencesEntity;
import com.goprepared.api.repository.DevicePushTokenRepository;
import com.goprepared.api.repository.NotificationRepository;
import com.goprepared.api.repository.UserPreferencesRepository;
import com.goprepared.api.web.dto.ApiDtos.UpdatePreferencesRequest;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    UserPreferencesRepository userPreferencesRepository;
    @Mock
    NotificationRepository notificationRepository;
    @Mock
    DevicePushTokenRepository devicePushTokenRepository;
    @InjectMocks
    NotificationService service;

    @Test
    void updatesPersistedPreferences() {
        User user = User.builder().id(1L).build();
        UserPreferencesEntity prefs = UserPreferencesEntity.builder()
                .userId(1L)
                .reminders(true)
                .checklistUpdates(true)
                .communityAlerts(false)
                .build();
        when(userPreferencesRepository.findById(1L)).thenReturn(Optional.of(prefs));
        when(userPreferencesRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var updated = service.updatePreferences(user, new UpdatePreferencesRequest(false, true, true));

        assertFalse(updated.reminders());
        assertTrue(updated.communityAlerts());
    }
}
