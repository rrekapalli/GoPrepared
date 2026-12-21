package com.goprepared.api.domain;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "google_id", unique = true)
    private String googleId;

    @Column(name = "microsoft_id", unique = true)
    private String microsoftId;

    private String name;
    private String email;

    @Column(name = "profile_picture")
    private String profilePicture;

    @Column(name = "contribution_score", nullable = false)
    @Builder.Default
    private int contributionScore = 0;

    @Column(name = "impact_score", nullable = false)
    @Builder.Default
    private int impactScore = 0;

    @Column(name = "verified_contributor", nullable = false)
    @Builder.Default
    private boolean verifiedContributor = false;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
    }
}
