package com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto;
import java.util.List;
import java.util.UUID;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionType;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.SupportedLanguage;

public record ComprehensionGroupResponse(
        UUID id,
        UUID readingContentId,
        String title,
        String stimulusText,
        String stimulusAudioUrl,
        ComprehensionType comprehensionType,
        SupportedLanguage language,
        List<ComprehensionQuestionResponse> questions) {
}
