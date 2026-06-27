package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain.model.ComprehensionSession;

public interface JpaComprehensionSessionRepository extends JpaRepository<ComprehensionSession, UUID> {
    Optional<ComprehensionSession> findBySessionId(UUID sessionId);
}
