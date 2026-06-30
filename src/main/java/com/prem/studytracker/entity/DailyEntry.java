package com.prem.studytracker.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "daily_entry")
@Data
@NoArgsConstructor
public class DailyEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate entryDate;

    // ── Course / Topic ───────────────────────────────────────────
    @Column(nullable = false, length = 200)
    @NotBlank(message = "Topic is required")
    private String topicStudied;        // e.g. "NumPy Arrays & Operations"

    @Column(length = 300)
    private String chapterOrSection;    // e.g. "Section 3 – NumPy Module, Lecture 12-18"

    @Column(length = 100)
    private String courseName;          // e.g. "DS/ML/DL/NLP Bootcamp – Krish Naik"

    // ── Time ────────────────────────────────────────────────────
    @DecimalMin(value = "0.0")
    @DecimalMax(value = "24.0")
    private Double hoursSpent;

    // ── Notes & Learnings ────────────────────────────────────────
    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String keyLearnings;        // What did I learn today?

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String challenges;          // What was difficult / confusing?

    @Column(columnDefinition = "NVARCHAR(MAX)")
    private String tomorrowPlan;        // Plan for next session

    // ── Tasks / To-Dos ───────────────────────────────────────────
    @OneToMany(mappedBy = "dailyEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TaskItem> tasks;

    // ── Resources ────────────────────────────────────────────────
    @OneToMany(mappedBy = "dailyEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResourceItem> resources;

    // ── Mood & Energy ────────────────────────────────────────────
    @Min(1) @Max(5)
    private Integer moodLevel;          // 1=Struggling, 2=Tired, 3=Neutral, 4=Good, 5=Excellent

    @Min(1) @Max(5)
    private Integer energyLevel;        // 1=Very Low ... 5=Very High

    @Column(length = 500)
    private String moodNote;            // Optional free text mood note

    // ── Status ───────────────────────────────────────────────────
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private EntryStatus status = EntryStatus.IN_PROGRESS;

    // ── Relations ────────────────────────────────────────────────
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "week_id")
    private StudyWeek week;

    // ── Audit ────────────────────────────────────────────────────
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (entryDate == null) entryDate = LocalDate.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum EntryStatus {
        IN_PROGRESS, COMPLETED, SKIPPED
    }
}
