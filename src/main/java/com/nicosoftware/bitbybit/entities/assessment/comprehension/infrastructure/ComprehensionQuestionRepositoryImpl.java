package com.nicosoftware.bitbybit.entities.assessment.comprehension.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionQuestion;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionQuestionRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ComprehensionQuestionRepositoryImpl implements ComprehensionQuestionRepository {

    private final JpaComprehensionQuestionRepository jpaRepository;

    @Override
    public Optional<ComprehensionQuestion> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    @Override
    public List<ComprehensionQuestion> findAllByComprehensionGroupIdOrderByDisplayOrderAsc(UUID comprehensionGroupId) {
        return jpaRepository.findAllByComprehensionGroupIdOrderByDisplayOrderAsc(comprehensionGroupId);
    }

    @Override
    public ComprehensionQuestion save(ComprehensionQuestion question) {
        return jpaRepository.save(question);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
