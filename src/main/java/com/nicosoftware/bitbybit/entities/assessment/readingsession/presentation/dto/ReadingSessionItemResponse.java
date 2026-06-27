package com.nicosoftware.bitbybit.entities.assessment.readingsession.presentation.dto;

import java.util.UUID;

public record ReadingSessionItemResponse(
        UUID id,
        String textItem,
        Double startTime,
        Double endTime) {
}