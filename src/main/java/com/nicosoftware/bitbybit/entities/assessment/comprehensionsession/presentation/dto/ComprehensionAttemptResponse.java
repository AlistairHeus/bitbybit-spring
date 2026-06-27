package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.presentation.dto;

import java.util.UUID;

public record ComprehensionAttemptResponse(
        UUID id,
        UUID questionId,
        Integer itemIndex,
        String questionText,
        String spokenTranscript,
        Boolean isCorrect,
        Double score,
        String aiFeedback,
        String audioUrl) {
}
