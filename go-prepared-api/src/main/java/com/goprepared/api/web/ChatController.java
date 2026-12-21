package com.goprepared.api.web;

import com.goprepared.api.domain.User;
import com.goprepared.api.service.ChatService;
import com.goprepared.api.web.dto.ApiDtos.ChatRequest;
import com.goprepared.api.web.dto.ApiDtos.ChatResponse;
import com.goprepared.api.web.dto.ApiDtos.ConversationDetailResponse;
import com.goprepared.api.web.dto.ApiDtos.ConversationSummaryResponse;
import com.goprepared.api.web.support.SecuritySupport;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/chat")
    public ChatResponse chat(@AuthenticationPrincipal User user, @RequestBody ChatRequest request) {
        return chatService.chat(SecuritySupport.requireUser(user), request);
    }

    @GetMapping("/conversations")
    public List<ConversationSummaryResponse> conversations(@AuthenticationPrincipal User user) {
        return chatService.list(SecuritySupport.requireUser(user));
    }

    @GetMapping("/conversations/{id}")
    public ConversationDetailResponse conversation(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return chatService.get(SecuritySupport.requireUser(user), id);
    }
}
