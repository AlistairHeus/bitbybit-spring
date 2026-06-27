package com.nicosoftware.bitbybit.entities.assessment.readingsession.presentation.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentType;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.SupportedLanguage;

public record ReadingSessionResponse(
                UUID id,
                UUID sessionId,
                OffsetDateTime timestamp,
                SupportedLanguage language,
                ReadingContentType contentType,
                UUID readingContentId,
                String audioSavePath,
                List<ReadingSessionItemResponse> items) {
}
