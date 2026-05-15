package com.digitaltherapy.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "safety_plan")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SafetyPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user;

    @Column(name = "warning_signs", columnDefinition = "TEXT")
    private String warningSigns;

    @Column(name = "internal_coping_strategies", columnDefinition = "TEXT")
    private String internalCopingStrategies;

    @Column(name = "social_contacts", columnDefinition = "TEXT")
    private String socialContacts;

    @Column(name = "professional_contacts", columnDefinition = "TEXT")
    private String professionalContacts;

    @Column(name = "safe_environment", columnDefinition = "TEXT")
    private String safeEnvironment;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();
}
