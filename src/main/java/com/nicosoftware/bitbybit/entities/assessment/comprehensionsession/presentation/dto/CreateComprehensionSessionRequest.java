package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.presentation.dto;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionType;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.SupportedLanguage;

public record CreateComprehensionSessionRequest(
        UUID sessionId,
        OffsetDateTime timestamp,
        ComprehensionType comprehensionType,
        UUID comprehensionGroupId,
        SupportedLanguage language,
        List<AttemptRequest> attempts) {
    public record AttemptRequest(
            UUID questionId,
            Integer itemIndex,
            String questionText,
            String spokenTranscript,
            Boolean isCorrect,
            Double score,
            String aiFeedback) {
    }
}
