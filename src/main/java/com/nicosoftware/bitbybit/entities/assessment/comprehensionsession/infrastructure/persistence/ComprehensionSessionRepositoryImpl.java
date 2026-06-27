package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain.ComprehensionSessionRepository;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain.model.ComprehensionSession;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ComprehensionSessionRepositoryImpl implements ComprehensionSessionRepository {
    private final JpaComprehensionSessionRepository jpaRepository;

    @Override
    public ComprehensionSession save(ComprehensionSession session) {
        return jpaRepository.save(session);
    }

    @Override
    public Optional<ComprehensionSession> findBySessionId(UUID sessionId) {
        return jpaRepository.findBySessionId(sessionId);
    }

    @Override
    public Optional<ComprehensionSession> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<ComprehensionSession> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }
}
