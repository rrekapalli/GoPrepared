package com.goprepared.api.service;

import com.goprepared.api.domain.TicketCommentEntity;
import com.goprepared.api.domain.TicketEntity;
import com.goprepared.api.domain.User;
import com.goprepared.api.repository.TicketCommentRepository;
import com.goprepared.api.repository.TicketRepository;
import com.goprepared.api.web.dto.ApiDtos.CreateTicketCommentRequest;
import com.goprepared.api.web.dto.ApiDtos.CreateTicketRequest;
import com.goprepared.api.web.dto.ApiDtos.TicketCommentListResponse;
import com.goprepared.api.web.dto.ApiDtos.TicketCommentResponse;
import com.goprepared.api.web.dto.ApiDtos.TicketListResponse;
import com.goprepared.api.web.dto.ApiDtos.TicketResponse;
import jakarta.persistence.EntityNotFoundException;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketCommentRepository ticketCommentRepository;

    @Transactional(readOnly = true)
    public TicketListResponse list(User user, int page, int pageSize) {
        List<TicketEntity> all = ticketRepository.findByUserOrderByUpdatedAtDesc(user);
        int from = Math.max(0, (page - 1) * pageSize);
        int to = Math.min(all.size(), from + pageSize);
        List<TicketResponse> items = from >= all.size()
                ? List.of()
                : all.subList(from, to).stream().map(this::toResponse).toList();
        return new TicketListResponse(items, page, pageSize, all.size());
    }

    @Transactional(readOnly = true)
    public TicketResponse get(User user, Long id) {
        return toResponse(owned(user, id));
    }

    @Transactional
    public TicketResponse create(User user, CreateTicketRequest request) {
        TicketEntity ticket = ticketRepository.save(TicketEntity.builder()
                .user(user)
                .subject(request.subject())
                .description(request.description())
                .category(request.category())
                .priority(request.priority() == null ? "MEDIUM" : request.priority())
                .status("OPEN")
                .build());
        return toResponse(ticket);
    }

    @Transactional(readOnly = true)
    public TicketCommentListResponse comments(User user, Long ticketId) {
        TicketEntity ticket = owned(user, ticketId);
        return new TicketCommentListResponse(ticketCommentRepository.findByTicketOrderByCreatedAtAsc(ticket).stream()
                .map(this::toComment)
                .toList());
    }

    @Transactional
    public TicketCommentResponse addComment(User user, Long ticketId, CreateTicketCommentRequest request) {
        TicketEntity ticket = owned(user, ticketId);
        TicketCommentEntity comment = ticketCommentRepository.save(TicketCommentEntity.builder()
                .ticket(ticket)
                .user(user)
                .body(request.body())
                .build());
        ticket.setUpdatedAt(Instant.now());
        ticketRepository.save(ticket);
        return toComment(comment);
    }

    @Transactional
    public TicketResponse updateStatus(User user, Long ticketId, String status) {
        TicketEntity ticket = owned(user, ticketId);
        ticket.setStatus(status.toUpperCase());
        ticket.setUpdatedAt(Instant.now());
        return toResponse(ticketRepository.save(ticket));
    }

    private TicketEntity owned(User user, Long id) {
        TicketEntity ticket = ticketRepository
                .findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Ticket not found"));
        if (!ticket.getUser().getId().equals(user.getId())) {
            throw new EntityNotFoundException("Ticket not found");
        }
        return ticket;
    }

    private TicketResponse toResponse(TicketEntity ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getSubject(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority(),
                ticket.getStatus(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt());
    }

    private TicketCommentResponse toComment(TicketCommentEntity comment) {
        return new TicketCommentResponse(
                comment.getId(),
                comment.getBody(),
                comment.getUser().getName(),
                comment.getCreatedAt());
    }
}
