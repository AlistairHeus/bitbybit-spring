package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain.model;

import java.util.UUID;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "comprehension_attempt_items")
@Getter
@Setter
public class ComprehensionAttemptItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comprehension_session_id", nullable = false)
    private ComprehensionSession comprehensionSession;

    @Column(name = "question_id", nullable = false)
    private UUID questionId;

    @Column(name = "item_index", nullable = false)
    private Integer itemIndex;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Column(name = "audio_save_path")
    private String audioSavePath;

    @Column(name = "spoken_transcript", columnDefinition = "TEXT")
    private String spokenTranscript;

    @Column(name = "is_correct")
    private Boolean isCorrect;

    @Column(name = "score")
    private Double score;

    @Column(name = "ai_feedback", columnDefinition = "TEXT")
    private String aiFeedback;
}
