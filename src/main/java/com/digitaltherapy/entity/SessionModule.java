package com.digitaltherapy.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "session_module")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionModule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    private String category;
}
