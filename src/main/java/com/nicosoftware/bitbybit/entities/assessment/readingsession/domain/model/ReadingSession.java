package com.nicosoftware.bitbybit.entities.assessment.readingsession.domain.model;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContent;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentType;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.SupportedLanguage;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "reading_sessions")
@Getter
@Setter
public class ReadingSession {
        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID id;

        @Column(name = "session_id", nullable = false)
        private UUID sessionId;

        @Column(name = "timestamp", nullable = false)
        private OffsetDateTime timestamp;

        @Enumerated(EnumType.STRING)
        @Column(name = "language", columnDefinition = "supported_language")
        @JdbcTypeCode(SqlTypes.NAMED_ENUM)
        private SupportedLanguage language;

        @Enumerated(EnumType.STRING)
        @Column(name = "content_type", columnDefinition = "reading_content_type")
        @JdbcTypeCode(SqlTypes.NAMED_ENUM)
        private ReadingContentType contentType;

        private String audioSavePath;

        @OneToMany(mappedBy = "readingSession", cascade = CascadeType.ALL, orphanRemoval = true)
        private List<ReadingSessionItem> items = new ArrayList<>();

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "reading_content_id", nullable = false)
        private ReadingContent readingContent;

        public void addItem(String textItem, Double startTime, Double endTime) {
                ReadingSessionItem item = new ReadingSessionItem();
                item.setTextItem(textItem);
                item.setStartTime(startTime);
                item.setEndTime(endTime);
                item.setReadingSession(this);
                this.items.add(item);
        }
}
