package com.nicosoftware.bitbybit.entities.assessment.comprehension.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ComprehensionQuestionRepository {
    Optional<ComprehensionQuestion> findById(UUID id);

    List<ComprehensionQuestion> findAllByComprehensionGroupIdOrderByDisplayOrderAsc(UUID comprehensionGroupId);

    ComprehensionQuestion save(ComprehensionQuestion question);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
