package com.nicosoftware.bitbybit.entities.assessment.comprehension.application;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nicosoftware.bitbybit.common.exception.ResourceNotFoundException;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroup;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroupRepository;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionQuestion;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionQuestionRepository;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.CreateComprehensionQuestionRequest;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.UpdateComprehensionQuestionRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComprehensionQuestionService {

    private final ComprehensionQuestionRepository questionRepository;
    private final ComprehensionGroupRepository groupRepository;

    @Transactional(readOnly = true)
    public ComprehensionQuestion getQuestionById(UUID id) {
        return questionRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Comprehension question not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<ComprehensionQuestion> getQuestionsByGroupId(UUID comprehensionGroupId) {
        if (!groupRepository.existsById(comprehensionGroupId)) {
            throw new ResourceNotFoundException("Comprehension group not found with ID: " + comprehensionGroupId);
        }
        return questionRepository.findAllByComprehensionGroupIdOrderByDisplayOrderAsc(comprehensionGroupId);
    }

    @Transactional
    public ComprehensionQuestion createQuestion(CreateComprehensionQuestionRequest request) {
        ComprehensionGroup parent = groupRepository.findById(request.comprehensionGroupId()).orElseThrow(
                () -> new ResourceNotFoundException("Comprehension group not found with ID: " + request.comprehensionGroupId()));

        ComprehensionQuestion q = new ComprehensionQuestion();
        q.setComprehensionGroup(parent);
        q.setQuestionText(request.questionText());
        q.setExpectedAnswer(request.expectedAnswer());

        int displayOrder = request.displayOrder() != null ? request.displayOrder() : (parent.getQuestions().size() + 1);
        q.setDisplayOrder(displayOrder);

        return questionRepository.save(q);
    }

    @Transactional
    public ComprehensionQuestion updateQuestion(UUID id, UpdateComprehensionQuestionRequest request) {
        ComprehensionQuestion q = getQuestionById(id);

        if (request.questionText() != null) {
            q.setQuestionText(request.questionText());
        }
        if (request.expectedAnswer() != null) {
            q.setExpectedAnswer(request.expectedAnswer());
        }
        if (request.displayOrder() != null) {
            q.setDisplayOrder(request.displayOrder());
        }

        return questionRepository.save(q);
    }

    @Transactional
    public void deleteQuestion(UUID id) {
        if (!questionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Comprehension question not found with ID: " + id);
        }
        questionRepository.deleteById(id);
    }
}
