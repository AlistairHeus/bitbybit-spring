package com.nicosoftware.bitbybit.entities.assessment.reading.application;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nicosoftware.bitbybit.common.exception.ResourceNotFoundException;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.ReadingContentRepository;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContent;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.ReadingContentQueryParams;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.UpdateReadingContentRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReadingContentService {
    private final ReadingContentRepository readingContentRepository;

    @Transactional(readOnly = true)
    public ReadingContent getReadingContentById(UUID id) {
        return readingContentRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Reading content not found with ID: " + id));
    }


    @Transactional(readOnly = true)
    public Page<ReadingContent> getReadingContentsByFilter(ReadingContentQueryParams queryParams,
            Pageable pageable) {
        return readingContentRepository.findAllByFilters(queryParams, pageable);
    }


    @Transactional
    public ReadingContent createReadingContent(ReadingContent readingContent) {
        return readingContentRepository.save(readingContent);
    }

    @Transactional
    public void deleteReadingContent(UUID id) {
        if (!readingContentRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Cannot delete. Reading content not found with ID: " + id);
        }
        readingContentRepository.deleteById(id);
    }


    @Transactional
    public ReadingContent updateReadingContent(UUID id, UpdateReadingContentRequest request) {
        ReadingContent content = readingContentRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("Reading content not found: " + id));

        // Update top-level fields
        content.updateDetails(request.title(), request.description(), request.contentType(),
                request.language(), request.rawText(), request.grade());

        // Delegate smart merging logic to the aggregate root
        content.updateItems(request.items());

        return readingContentRepository.save(content);
    }
}
