package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain.model.ComprehensionSession;

public interface ComprehensionSessionRepository {
    ComprehensionSession save(ComprehensionSession session);
    Optional<ComprehensionSession> findBySessionId(UUID sessionId);
    Optional<ComprehensionSession> findById(UUID id);
    Page<ComprehensionSession> findAll(Pageable pageable);
}
