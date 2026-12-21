package com.goprepared.api.web;

import com.goprepared.api.domain.User;
import com.goprepared.api.service.NotificationService;
import com.goprepared.api.web.dto.ApiDtos.NotificationResponse;
import com.goprepared.api.web.dto.ApiDtos.PushTokenRequest;
import com.goprepared.api.web.dto.ApiDtos.UpdatePreferencesRequest;
import com.goprepared.api.web.dto.ApiDtos.UserPreferencesResponse;
import com.goprepared.api.web.support.SecuritySupport;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/api/v1/users/me/preferences")
    public UserPreferencesResponse preferences(@AuthenticationPrincipal User user) {
        return notificationService.getPreferences(SecuritySupport.requireUser(user));
    }

    @PutMapping("/api/v1/users/me/preferences")
    public UserPreferencesResponse updatePreferences(
            @AuthenticationPrincipal User user, @RequestBody UpdatePreferencesRequest request) {
        return notificationService.updatePreferences(SecuritySupport.requireUser(user), request);
    }

    @GetMapping("/api/v1/notifications")
    public List<NotificationResponse> list(@AuthenticationPrincipal User user) {
        return notificationService.list(SecuritySupport.requireUser(user));
    }

    @PostMapping("/api/v1/notifications/{id}/read")
    public NotificationResponse read(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return notificationService.markRead(SecuritySupport.requireUser(user), id);
    }

    @PostMapping("/api/v1/users/me/push-token")
    public void pushToken(@AuthenticationPrincipal User user, @Valid @RequestBody PushTokenRequest request) {
        notificationService.registerPushToken(SecuritySupport.requireUser(user), request);
    }
}
