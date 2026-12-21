package com.goprepared.api.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_preferences")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPreferencesEntity {
    @Id
    @Column(name = "user_id")
    private Long userId;

    @Builder.Default
    private boolean reminders = true;

    @Column(name = "checklist_updates")
    @Builder.Default
    private boolean checklistUpdates = true;

    @Column(name = "community_alerts")
    @Builder.Default
    private boolean communityAlerts = false;
}
