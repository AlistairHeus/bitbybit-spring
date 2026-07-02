package com.nicosoftware.bitbybit.entities.assessment.comprehension.infrastructure;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionQuestion;

public interface JpaComprehensionQuestionRepository extends JpaRepository<ComprehensionQuestion, UUID> {
    List<ComprehensionQuestion> findAllByComprehensionGroupIdOrderByDisplayOrderAsc(UUID comprehensionGroupId);
}
