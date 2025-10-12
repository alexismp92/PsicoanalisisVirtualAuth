package com.psicovirtual.auth.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "EDUCATIONS")
public class Education {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "education_seq")
    @SequenceGenerator(name = "education_seq", sequenceName = "educations_sequence", allocationSize = 1)
    private Long educationId;
    private String fieldOfStudy;
    @OneToOne
    @JoinColumn(name = "degree_id", nullable = false)
    private Degree degree;
}
