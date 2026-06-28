package com.nicosoftware.bitbybit.entities.assessment.comprehension.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.UpdateComprehensionGroupRequest;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.SupportedLanguage;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "comprehension_groups")
public class ComprehensionGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = true)
    private UUID readingContentId;

    private String title;

    @Column(name = "stimulus_text", columnDefinition = "TEXT")
    private String stimulusText;

    @Column(name = "stimulus_audio_url")
    private String stimulusAudioUrl;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "comprehension_type")
    private ComprehensionType comprehensionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "language", columnDefinition = "supported_language")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private SupportedLanguage language;

    @OneToMany(mappedBy = "comprehensionGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder ASC")
    private List<ComprehensionQuestion> questions = new ArrayList<>();

    public void addQuestion(String questionText, String expectedAnswer) {
        ComprehensionQuestion q = new ComprehensionQuestion();
        q.setQuestionText(questionText);
        q.setExpectedAnswer(expectedAnswer);
        q.setDisplayOrder(this.questions.size() + 1);
        q.setComprehensionGroup(this);
        this.questions.add(q);
    }

    public void updateDetails(UUID readingContentId, String title, String stimulusText,
            String stimulusAudioUrl, ComprehensionType comprehensionType, SupportedLanguage language) {
        this.readingContentId = readingContentId;
        this.title = title;
        this.stimulusText = stimulusText;
        this.stimulusAudioUrl = stimulusAudioUrl;
        this.comprehensionType = comprehensionType;
        this.language = language != null ? language : SupportedLanguage.EN;
    }

    public void updateQuestions(List<UpdateComprehensionGroupRequest.QuestionRequest> inboundQuestions) {
        if (this.questions == null) {
            this.questions = new ArrayList<>();
        }

        if (inboundQuestions == null || inboundQuestions.isEmpty()) {
            this.questions.clear();
            return;
        }

        List<ComprehensionQuestion> updatedList = new ArrayList<>();
        int runningOrder = 1;

        for (int i = 0; i < inboundQuestions.size(); i++) {
            var dto = inboundQuestions.get(i);

            if (i < this.questions.size()) {
                ComprehensionQuestion existing = this.questions.get(i);
                existing.setQuestionText(dto.questionText());
                existing.setExpectedAnswer(dto.expectedAnswer());
                existing.setDisplayOrder(runningOrder++);
                updatedList.add(existing);
            } else {
                ComprehensionQuestion newQ = new ComprehensionQuestion();
                newQ.setQuestionText(dto.questionText());
                newQ.setExpectedAnswer(dto.expectedAnswer());
                newQ.setDisplayOrder(runningOrder++);
                newQ.setComprehensionGroup(this);
                updatedList.add(newQ);
            }
        }

        this.questions.clear();
        this.questions.addAll(updatedList);
    }
}
