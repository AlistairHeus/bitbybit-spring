package com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto;

public record UpdateComprehensionQuestionRequest(Integer displayOrder, String questionText,
        String expectedAnswer) {
}
