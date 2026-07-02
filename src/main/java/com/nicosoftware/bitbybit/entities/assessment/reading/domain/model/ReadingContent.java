package com.nicosoftware.bitbybit.entities.assessment.reading.domain.model;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "reading_contents")
@Getter
@Setter
public class ReadingContent {

    @Id
    @GeneratedValue
    private UUID id;

    private String title;
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "content_type", columnDefinition = "reading_content_type")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private ReadingContentType contentType;

    @Enumerated(EnumType.STRING)
    @Column(name = "language", columnDefinition = "supported_language")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private SupportedLanguage language;

    @Column(name = "grade")
    private Short grade;

    @Column(name = "raw_text")
    private String rawText;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "readingContent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("display_order ASC")
    private List<ReadingContentItem> items;

    public void addItem(String text, String mediaUrl, List<String> accepted, List<String> rejected) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }

        ReadingContentItem item = new ReadingContentItem();
        item.setText(text);
        item.setMediaUrl(mediaUrl);
        item.setAccepted(accepted);
        item.setRejected(rejected);
        item.setDisplayOrder(this.items.size() + 1);
        item.setReadingContent(this); // Maintains the foreign key back-reference

        this.items.add(item);
    }


    public void updateDetails(String title, String description, ReadingContentType contentType,
            SupportedLanguage language, String rawText, Short grade) {
        this.title = title;
        this.description = description;
        this.contentType = contentType;
        this.language = language;
        this.rawText = rawText;
        this.grade = grade;
    }
}
