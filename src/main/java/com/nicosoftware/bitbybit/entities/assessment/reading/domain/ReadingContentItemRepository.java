package com.nicosoftware.bitbybit.entities.assessment.reading.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentItem;

public interface ReadingContentItemRepository {
    Optional<ReadingContentItem> findById(UUID id);

    List<ReadingContentItem> findAllByReadingContentIdOrderByDisplayOrderAsc(UUID readingContentId);

    ReadingContentItem save(ReadingContentItem item);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
