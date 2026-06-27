package com.nicosoftware.bitbybit.entities.assessment.readingsession.domain;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.domain.model.ReadingSession;

public interface ReadingSessionRepository {
    ReadingSession save(ReadingSession readingSession);

    Optional<ReadingSession> findBySessionId(UUID sessionId);

    Page<ReadingSession> findAll(Pageable pageable);
}
