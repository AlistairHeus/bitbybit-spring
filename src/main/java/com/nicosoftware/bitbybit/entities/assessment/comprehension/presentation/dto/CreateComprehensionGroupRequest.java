package com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto;

import java.util.List;
import java.util.UUID;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionType;

public record CreateComprehensionGroupRequest(
        UUID readingContentId,
        String title,
        String stimulusText,
        String stimulusAudioUrl,
        ComprehensionType comprehensionType,
        List<QuestionRequest> questions) {
    public record QuestionRequest(String questionText, String expectedAnswer) {
    }
}
