package com.nicosoftware.bitbybit.entities.assessment.reading.domain.model;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "reading_content_items")
@Getter
@Setter
public class ReadingContentItem {

    @GeneratedValue
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reading_content_id", nullable = false)
    private ReadingContent readingContent;

    @Column(name = "display_order")
    private Integer displayOrder;

    @Column(nullable = false)
    private String text;

    @Column(name = "media_url")
    private String mediaUrl;

    @Column(name = "accepted", columnDefinition = "text[]")
    private List<String> accepted;

    @Column(name = "rejected", columnDefinition = "text[]")
    private List<String> rejected;
}
