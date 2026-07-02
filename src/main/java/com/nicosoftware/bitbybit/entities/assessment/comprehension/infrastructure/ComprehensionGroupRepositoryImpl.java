package com.nicosoftware.bitbybit.entities.assessment.comprehension.infrastructure;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroup;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroupRepository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ComprehensionGroupRepositoryImpl implements ComprehensionGroupRepository {
    private final JpaComprehensionGroupRepository jpaRepository;

    @Override
    public ComprehensionGroup save(ComprehensionGroup group) {
        return jpaRepository.save(group);
    }

    @Override
    public Optional<ComprehensionGroup> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<ComprehensionGroup> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }
}
