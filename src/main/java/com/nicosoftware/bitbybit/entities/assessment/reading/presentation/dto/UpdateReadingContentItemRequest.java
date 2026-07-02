package com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto;

import java.util.List;

public record UpdateReadingContentItemRequest(Integer displayOrder, String text, String mediaUrl,
        List<String> accepted, List<String> rejected) {
}
