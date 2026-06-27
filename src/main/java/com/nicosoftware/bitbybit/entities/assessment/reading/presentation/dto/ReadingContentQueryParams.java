package com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto;

import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentType;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.SupportedLanguage;

public record ReadingContentQueryParams(String search, ReadingContentType contentType,
                SupportedLanguage language, Short grade) {
}
