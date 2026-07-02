package com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto;

import java.util.List;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentType;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.SupportedLanguage;

public record CreateReadingContentRequest(String title, String description,
        ReadingContentType contentType, SupportedLanguage language, String rawText, Short grade,
        List<ItemRequest> items) {
    public record ItemRequest(String text, String mediaUrl, List<String> accepted, List<String> rejected) {
    }
}
