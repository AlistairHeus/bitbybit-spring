package com.nicosoftware.bitbybit.entities.assessment.reading.infrastructure.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentItem;

public interface JpaReadingContentItemRepository extends JpaRepository<ReadingContentItem, UUID> {
    List<ReadingContentItem> findAllByReadingContentIdOrderByDisplayOrderAsc(UUID readingContentId);
}
