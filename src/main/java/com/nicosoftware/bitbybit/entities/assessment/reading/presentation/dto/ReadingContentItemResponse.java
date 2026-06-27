package com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto;

import java.util.List;
import java.util.UUID;

public record ReadingContentItemResponse(UUID id, Integer displayOrder, String text,
                List<String> accepted, List<String> rejected) {
}
