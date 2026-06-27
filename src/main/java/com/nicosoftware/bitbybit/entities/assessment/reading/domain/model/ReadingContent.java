package com.nicosoftware.bitbybit.entities.assessment.reading.domain.model;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.UpdateReadingContentRequest;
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

    public void addItem(String text, List<String> accepted, List<String> rejected) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }

        ReadingContentItem item = new ReadingContentItem();
        item.setText(text);
        item.setAccepted(accepted);
        item.setRejected(rejected);
        item.setDisplayOrder(this.items.size() + 1);
        item.setReadingContent(this); // Maintains the foreign key back-reference

        this.items.add(item);
    }

    public void updateItems(List<UpdateReadingContentRequest.UpdateItemRequest> inboundItems) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }

        if (inboundItems == null || inboundItems.isEmpty()) {
            this.items.clear();
            return;
        }

        List<ReadingContentItem> updatedList = new ArrayList<>();
        int runningOrder = 1;

        for (int i = 0; i < inboundItems.size(); i++) {
            var dto = inboundItems.get(i);

            if (i < this.items.size()) {
                // Update the existing item at this index (preserves its UUID!)
                ReadingContentItem existingItem = this.items.get(i);
                existingItem.setText(dto.text());
                existingItem.setAccepted(dto.accepted());
                existingItem.setRejected(dto.rejected());
                existingItem.setDisplayOrder(runningOrder++);
                updatedList.add(existingItem);
            } else {
                // The array got bigger, so create a new item
                ReadingContentItem newItem = new ReadingContentItem();
                newItem.setText(dto.text());
                newItem.setAccepted(dto.accepted());
                newItem.setRejected(dto.rejected());
                newItem.setDisplayOrder(runningOrder++);
                newItem.setReadingContent(this);
                updatedList.add(newItem);
            }
        }

        this.items.clear();
        this.items.addAll(updatedList);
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
