package com.prem.studytracker.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "resource_item")
@Data
@NoArgsConstructor
public class ResourceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String title;               // e.g. "NumPy Official Docs"

    @Column(length = 500)
    private String url;                 // URL if applicable

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ResourceType type;          // VIDEO, ARTICLE, BOOK, DOCS, OTHER

    @Column(length = 200)
    private String notes;               // Quick note about the resource

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "daily_entry_id", nullable = false)
    private DailyEntry dailyEntry;

    public enum ResourceType {
        VIDEO, ARTICLE, BOOK, DOCS, GITHUB, OTHER
    }
}
