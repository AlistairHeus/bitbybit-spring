package com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation;

import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.application.ComprehensionGroupService;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroup;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.ComprehensionGroupResponse;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.ComprehensionQuestionResponse;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.CreateComprehensionGroupRequest;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.UpdateComprehensionGroupRequest;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/comprehension-groups")
@RequiredArgsConstructor
public class ComprehensionGroupController {

    private final ComprehensionGroupService groupService;

    @GetMapping("/{id}")
    public ResponseEntity<ComprehensionGroupResponse> getById(@PathVariable UUID id) {
        ComprehensionGroup group = groupService.getById(id);
        return ResponseEntity.ok(mapToResponse(group));
    }

    @GetMapping
    public ResponseEntity<Page<ComprehensionGroupResponse>> getAll(
            @PageableDefault(page = 0, size = 20, sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {
        Page<ComprehensionGroup> domainPage = groupService.getAll(pageable);
        return ResponseEntity.ok(domainPage.map(this::mapToResponse));
    }

    @PostMapping
    public ResponseEntity<ComprehensionGroupResponse> createGroup(
            @RequestBody CreateComprehensionGroupRequest request) {
        ComprehensionGroup savedGroup = groupService.createGroup(request);
        return new ResponseEntity<>(mapToResponse(savedGroup), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ComprehensionGroupResponse> updateGroup(@PathVariable UUID id,
            @RequestBody UpdateComprehensionGroupRequest request) {
        ComprehensionGroup updatedGroup = groupService.updateGroup(id, request);
        return ResponseEntity.ok(mapToResponse(updatedGroup));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(@PathVariable UUID id) {
        groupService.deleteGroup(id);
        return ResponseEntity.noContent().build();
    }

    private ComprehensionGroupResponse mapToResponse(ComprehensionGroup group) {
        var questionResponses = group.getQuestions().stream()
                .map(q -> new ComprehensionQuestionResponse(q.getId(), q.getDisplayOrder(),
                        q.getQuestionText(), q.getExpectedAnswer()))
                .toList();

        return new ComprehensionGroupResponse(group.getId(), group.getReadingContentId(),
                group.getTitle(), group.getStimulusText(), group.getStimulusAudioUrl(),
                group.getComprehensionType(), group.getLanguage(), questionResponses);
    }
}
