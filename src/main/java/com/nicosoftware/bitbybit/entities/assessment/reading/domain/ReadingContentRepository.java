package com.nicosoftware.bitbybit.entities.assessment.reading.domain;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContent;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.ReadingContentQueryParams;

public interface ReadingContentRepository {
    Optional<ReadingContent> findById(UUID id);


    Page<ReadingContent> findAllByFilters(ReadingContentQueryParams params, Pageable pageable);

    ReadingContent save(ReadingContent readingContent);

    boolean existsById(UUID id);

    void deleteById(UUID id);

}
