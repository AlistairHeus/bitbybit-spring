package com.nicosoftware.bitbybit.entities.assessment.comprehension.domain;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ComprehensionGroupRepository {

    ComprehensionGroup save(ComprehensionGroup group);

    Optional<ComprehensionGroup> findById(UUID id);

    Page<ComprehensionGroup> findAll(Pageable pageable);

    void deleteById(UUID id);

    boolean existsById(UUID id);
}
