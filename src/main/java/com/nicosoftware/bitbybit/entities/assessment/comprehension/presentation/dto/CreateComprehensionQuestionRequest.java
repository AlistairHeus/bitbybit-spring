package com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto;

import java.util.UUID;

public record CreateComprehensionQuestionRequest(UUID comprehensionGroupId, Integer displayOrder,
        String questionText, String expectedAnswer) {
}
