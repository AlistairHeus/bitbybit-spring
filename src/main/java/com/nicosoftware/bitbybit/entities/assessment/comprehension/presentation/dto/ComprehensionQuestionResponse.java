package com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto;

import java.util.UUID;

public record ComprehensionQuestionResponse(
        UUID id,
        Integer displayOrder,
        String questionText,
        String expectedAnswer) {
}
