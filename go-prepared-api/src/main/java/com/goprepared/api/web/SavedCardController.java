package com.goprepared.api.web;

import com.goprepared.api.domain.User;
import com.goprepared.api.service.SavedCardService;
import com.goprepared.api.web.dto.ApiDtos.SavedCardResponse;
import com.goprepared.api.web.support.SecuritySupport;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Saved cards")
@SecurityRequirement(name = "bearerAuth")
public class SavedCardController {

    private final SavedCardService savedCardService;

    @PostMapping("/api/v1/cards/{id}/save")
    public SavedCardResponse save(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return savedCardService.save(SecuritySupport.requireUser(user), id);
    }

    @DeleteMapping("/api/v1/cards/{id}/save")
    public void unsave(@AuthenticationPrincipal User user, @PathVariable Long id) {
        savedCardService.unsave(SecuritySupport.requireUser(user), id);
    }

    @GetMapping("/api/v1/saved-cards")
    public List<SavedCardResponse> list(@AuthenticationPrincipal User user) {
        return savedCardService.list(SecuritySupport.requireUser(user));
    }
}
