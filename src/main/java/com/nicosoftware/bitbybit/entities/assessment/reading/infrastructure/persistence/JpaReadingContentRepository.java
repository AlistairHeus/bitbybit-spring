package com.nicosoftware.bitbybit.entities.assessment.reading.infrastructure.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContent;

public interface JpaReadingContentRepository extends JpaRepository<ReadingContent, UUID>,
                JpaSpecificationExecutor<ReadingContent> {
}
