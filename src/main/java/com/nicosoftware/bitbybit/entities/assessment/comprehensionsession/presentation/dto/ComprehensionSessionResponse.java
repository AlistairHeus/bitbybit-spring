package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.presentation.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionType;

public record ComprehensionSessionResponse(
        UUID id,
        UUID sessionId,
        OffsetDateTime timestamp,
        ComprehensionType comprehensionType,
        UUID comprehensionGroupId,
        String comprehensionTitle,
        List<ComprehensionAttemptResponse> attempts) {
}
