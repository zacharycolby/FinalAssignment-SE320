package com.digitaltherapy.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "coping_strategy")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CopingStrategy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String category;
}
