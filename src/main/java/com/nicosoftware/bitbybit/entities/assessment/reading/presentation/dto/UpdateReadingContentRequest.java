package com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto;

import java.util.List;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentType;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.SupportedLanguage;

public record UpdateReadingContentRequest(String title, String description,
                ReadingContentType contentType, SupportedLanguage language, String rawText,
                Short grade, List<UpdateItemRequest> items) {

        public record UpdateItemRequest(String text, List<String> accepted, List<String> rejected) {
        }
}
