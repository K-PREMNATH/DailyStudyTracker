package com.prem.studytracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "study_phase")
@Data
@NoArgsConstructor
public class StudyPhase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;           // e.g. "Phase 1: Python & ML Foundations"

    @Column(length = 200)
    private String subtitle;        // e.g. "Data Science + ML Bootcamp (Krish Naik)"

    @Column(length = 500)
    private String goal;

    private Integer phaseNumber;    // 1 or 2

    private Integer totalWeeks;

    @OneToMany(mappedBy = "phase", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<StudyWeek> weeks;
}
