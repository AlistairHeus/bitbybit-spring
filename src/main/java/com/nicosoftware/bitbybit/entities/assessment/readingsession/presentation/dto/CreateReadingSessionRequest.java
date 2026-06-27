package com.nicosoftware.bitbybit.entities.assessment.readingsession.presentation.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentType;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.SupportedLanguage;

public record CreateReadingSessionRequest(UUID sessionId, OffsetDateTime timestamp,
                SupportedLanguage language, UUID readingContentId, ReadingContentType contentType,
                List<CreateReadingSessionItemRequest> items) {

}
