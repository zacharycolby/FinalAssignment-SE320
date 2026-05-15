package com.digitaltherapy.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cognitive_distortion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CognitiveDistortion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;
}
