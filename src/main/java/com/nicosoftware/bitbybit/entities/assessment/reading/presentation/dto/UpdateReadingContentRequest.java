package com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto;

import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentType;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.SupportedLanguage;

public record UpdateReadingContentRequest(String title, String description,
        ReadingContentType contentType, SupportedLanguage language, String rawText,
        Short grade) {
}
