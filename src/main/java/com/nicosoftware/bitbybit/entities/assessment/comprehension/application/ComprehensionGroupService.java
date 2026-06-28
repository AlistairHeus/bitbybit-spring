package com.nicosoftware.bitbybit.entities.assessment.comprehension.application;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nicosoftware.bitbybit.common.exception.ResourceNotFoundException;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroup;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroupRepository;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.CreateComprehensionGroupRequest;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.UpdateComprehensionGroupRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComprehensionGroupService {
    private final ComprehensionGroupRepository groupRepository;

    @Transactional(readOnly = true)
    public ComprehensionGroup getById(UUID id) {
        return groupRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Comprehension group not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Page<ComprehensionGroup> getAll(Pageable pageable) {
        return groupRepository.findAll(pageable);
    }

    @Transactional
    public ComprehensionGroup createGroup(CreateComprehensionGroupRequest request) {
        ComprehensionGroup group = new ComprehensionGroup();
        group.updateDetails(request.readingContentId(), request.title(), request.stimulusText(),
                request.stimulusAudioUrl(), request.comprehensionType(), request.language());

        if (request.questions() != null) {
            request.questions().forEach(q -> group.addQuestion(q.questionText(), q.expectedAnswer()));
        }

        return groupRepository.save(group);
    }

    @Transactional
    public ComprehensionGroup updateGroup(UUID id, UpdateComprehensionGroupRequest request) {
        ComprehensionGroup group = getById(id);

        group.updateDetails(request.readingContentId(), request.title(), request.stimulusText(),
                request.stimulusAudioUrl(), request.comprehensionType(), request.language());

        group.updateQuestions(request.questions());

        return groupRepository.save(group);
    }

    @Transactional
    public void deleteGroup(UUID id) {
        if (groupRepository.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("Cannot delete. Comprehension group not found with ID: " + id);
        }
        groupRepository.deleteById(id);
    }
}
