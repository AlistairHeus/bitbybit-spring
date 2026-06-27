package com.nicosoftware.bitbybit.entities.assessment.readingsession.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.domain.model.ReadingSession;

public interface JpaReadingSessionRepository extends JpaRepository<ReadingSession, UUID>,
                JpaSpecificationExecutor<ReadingSession> {

        Optional<ReadingSession> findBySessionId(UUID sessionId);

        Optional<ReadingSession> findByReadingContentId(UUID readingContentId);
}
