package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain.model;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroup;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionType;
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
@Table(name = "comprehension_sessions")
@Getter
@Setter
public class ComprehensionSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "timestamp", nullable = false)
    private OffsetDateTime timestamp;

    @Enumerated(EnumType.STRING)
    @Column(name = "comprehension_type", columnDefinition = "comprehension_type")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private ComprehensionType comprehensionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "language", columnDefinition = "supported_language")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private SupportedLanguage language;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comprehension_group_id", nullable = false)
    private ComprehensionGroup comprehensionGroup;

    @OneToMany(mappedBy = "comprehensionSession", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ComprehensionAttemptItem> attempts = new ArrayList<>();

    public void addAttempt(ComprehensionAttemptItem attempt) {
        attempt.setComprehensionSession(this);
        this.attempts.add(attempt);
    }
}
