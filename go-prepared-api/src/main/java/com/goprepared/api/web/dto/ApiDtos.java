package com.goprepared.api.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class ApiDtos {
    private ApiDtos() {}

    public record AuthResponse(String accessToken, UserResponse user) {}

    public record OAuthConfigResponse(
            String googleClientId, String microsoftClientId, String microsoftTenantId, String microsoftRedirectUri) {}

    public record GoogleAuthRequest(@NotBlank String idToken) {}

    public record MicrosoftAuthRequest(@NotBlank String idToken) {}

    public record DevAuthRequest(@NotBlank String email, String name) {}

    public record UserResponse(Long id, String name, String email, String profilePicture) {}

    public record UserStatsResponse(
            int journeysCreated,
            int cardsCompleted,
            int checklistDone,
            int savedCards,
            int contributionScore,
            int impactScore,
            boolean verifiedContributor) {}

    public record CreateJourneyRequest(@NotBlank String query) {}

    public record JourneyResponse(
            Long id,
            String title,
            String originalQuery,
            String status,
            int progressPercent,
            Instant createdAt,
            String journeyType,
            String journeySubtype,
            String activity,
            String location) {}

    public record JourneyStatusResponse(
            Long journeyId,
            String status,
            int progressPercent,
            int cardsCompleted,
            int cardsTotal,
            int checklistCompleted,
            int checklistTotal,
            int savedCards,
            int tipCount,
            int warningCount) {}

    public record CardResponse(
            Long id,
            String title,
            String summary,
            String category,
            String icon,
            int displayOrder,
            boolean viewed,
            boolean saved,
            Map<String, Object> detail) {}

    public record AskRequest(@NotBlank String question) {}

    public record AskResponse(String answer) {}

    public record GenerateJourneyResponse(Long journeyId, int cardCount) {}

    public record ChecklistItemResponse(
            Long id, String title, String description, String category, int displayOrder, boolean completed, boolean userAdded) {}

    public record AddChecklistItemRequest(
            @NotBlank String title, String description, String category) {}

    public record ChecklistResponse(
            Long journeyId, String title, int completionPercent, List<ChecklistItemResponse> items) {}

    public record KnowledgeCategoryResponse(String name, String icon, int journeyCount) {}

    public record KnowledgeNodeResponse(String nodeType, String name, String description) {}

    public record KnowledgeEdgeResponse(String sourceName, String targetName, String relationshipType) {}

    public record KnowledgeTemplateResponse(
            String templateKey,
            String title,
            String journeyType,
            String journeySubtype,
            String activity,
            String location,
            String suggestedQuery) {}

    public record SimilarJourneyResponse(
            Long id, String title, String originalQuery, String source, int progressPercent) {}

    public record CommunityInsightResponse(
            Long id,
            String insightType,
            String title,
            String content,
            String journeyContext,
            String severity,
            int votes,
            int confirmationCount) {}

    public record ContributeInsightRequest(
            @NotBlank String insightType,
            @NotBlank String title,
            @NotBlank String content,
            String journeyContext,
            String severity,
            Long journeyId) {}

    public record VoteInsightRequest(@NotNull Long insightId, boolean helpful) {}

    public record VoteInsightResponse(Long insightId, int votes, boolean helpful) {}

    public record SavedCardResponse(
            Long cardId, Long journeyId, String title, String summary, String category, String journeyTitle) {}

    public record UserPreferencesResponse(boolean reminders, boolean checklistUpdates, boolean communityAlerts) {}

    public record UpdatePreferencesRequest(Boolean reminders, Boolean checklistUpdates, Boolean communityAlerts) {}

    public record NotificationResponse(
            Long id, Long journeyId, String title, String body, String kind, boolean read, Instant createdAt) {}

    public record PushTokenRequest(@NotBlank String platform, @NotBlank String token) {}

    public record ConfirmInsightResponse(Long insightId, int confirmationCount, boolean confirmed) {}

    public record ChatRequest(String message, Long journeyId, Long cardId, Long conversationId) {}

    public record ChatResponse(Long conversationId, String answer) {}

    public record ConversationSummaryResponse(Long id, String title, Long journeyId, Long cardId, Instant updatedAt) {}

    public record ConversationMessageResponse(String role, String content, Instant createdAt) {}

    public record ConversationDetailResponse(
            Long id, String title, Long journeyId, Long cardId, List<ConversationMessageResponse> messages) {}

    public record TicketResponse(
            Long id,
            String subject,
            String description,
            String category,
            String priority,
            String status,
            Instant createdAt,
            Instant updatedAt) {}

    public record TicketListResponse(List<TicketResponse> items, int page, int pageSize, long total) {}

    public record CreateTicketRequest(
            @NotBlank String subject, @NotBlank String description, String category, String priority) {}

    public record TicketCommentResponse(Long id, String body, String authorName, Instant createdAt) {}

    public record TicketCommentListResponse(List<TicketCommentResponse> items) {}

    public record CreateTicketCommentRequest(@NotBlank String body) {}

    public record UpdateTicketStatusRequest(@NotBlank String status) {}

    public record SearchHitResponse(String kind, Long id, String title, String snippet, double score) {}

    public record RecommendationResponse(String title, String query, String reason) {}

    public record PublicPreparationRequest(@NotBlank String query) {}

    public record ErrorResponse(String error, String message, Instant timestamp) {}
}
