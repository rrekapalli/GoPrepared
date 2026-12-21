package com.goprepared.api.web;

import com.goprepared.api.domain.User;
import com.goprepared.api.service.TicketService;
import com.goprepared.api.web.dto.ApiDtos.*;
import com.goprepared.api.web.support.SecuritySupport;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TicketController {

    private final TicketService ticketService;

    @GetMapping
    public TicketListResponse list(
            @AuthenticationPrincipal User user,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ticketService.list(SecuritySupport.requireUser(user), page, pageSize);
    }

    @GetMapping("/{id}")
    public TicketResponse get(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return ticketService.get(SecuritySupport.requireUser(user), id);
    }

    @PostMapping
    public TicketResponse create(@AuthenticationPrincipal User user, @Valid @RequestBody CreateTicketRequest request) {
        return ticketService.create(SecuritySupport.requireUser(user), request);
    }

    @GetMapping("/{id}/comments")
    public TicketCommentListResponse comments(@AuthenticationPrincipal User user, @PathVariable Long id) {
        return ticketService.comments(SecuritySupport.requireUser(user), id);
    }

    @PostMapping("/{id}/comments")
    public TicketCommentResponse comment(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody CreateTicketCommentRequest request) {
        return ticketService.addComment(SecuritySupport.requireUser(user), id, request);
    }

    @PatchMapping("/{id}")
    public TicketResponse updateStatus(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody UpdateTicketStatusRequest request) {
        return ticketService.updateStatus(SecuritySupport.requireUser(user), id, request.status());
    }
}
