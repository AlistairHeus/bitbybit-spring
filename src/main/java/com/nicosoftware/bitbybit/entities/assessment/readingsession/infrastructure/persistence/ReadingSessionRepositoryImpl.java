package com.nicosoftware.bitbybit.entities.assessment.readingsession.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.domain.ReadingSessionRepository;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.domain.model.ReadingSession;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ReadingSessionRepositoryImpl implements ReadingSessionRepository {

    private final JpaReadingSessionRepository jpaRepository;

    @Override
    public ReadingSession save(ReadingSession readingSession) {
        return jpaRepository.save(readingSession);
    }

    @Override
    public Optional<ReadingSession> findBySessionId(UUID sessionId) {
        return jpaRepository.findBySessionId(sessionId);
    }

    @Override
    public Page<ReadingSession> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }
}
