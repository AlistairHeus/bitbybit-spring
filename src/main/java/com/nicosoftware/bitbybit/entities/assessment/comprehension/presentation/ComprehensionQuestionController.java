package com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation;

import java.util.List;
import java.util.UUID;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.application.ComprehensionQuestionService;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionQuestion;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.ComprehensionQuestionResponse;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.CreateComprehensionQuestionRequest;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.presentation.dto.UpdateComprehensionQuestionRequest;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/comprehension-questions")
@RequiredArgsConstructor
public class ComprehensionQuestionController {

    private final ComprehensionQuestionService questionService;

    @GetMapping("/{id}")
    public ResponseEntity<ComprehensionQuestionResponse> getQuestionById(@PathVariable UUID id) {
        ComprehensionQuestion question = questionService.getQuestionById(id);
        return ResponseEntity.ok(mapToResponse(question));
    }

    @GetMapping
    public ResponseEntity<List<ComprehensionQuestionResponse>> getQuestionsByGroupId(
            @RequestParam UUID comprehensionGroupId) {
        List<ComprehensionQuestion> questions = questionService.getQuestionsByGroupId(comprehensionGroupId);
        List<ComprehensionQuestionResponse> responses = questions.stream().map(this::mapToResponse).toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<ComprehensionQuestionResponse> createQuestion(
            @RequestBody CreateComprehensionQuestionRequest request) {
        ComprehensionQuestion question = questionService.createQuestion(request);
        return new ResponseEntity<>(mapToResponse(question), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ComprehensionQuestionResponse> updateQuestion(@PathVariable UUID id,
            @RequestBody UpdateComprehensionQuestionRequest request) {
        ComprehensionQuestion updatedQuestion = questionService.updateQuestion(id, request);
        return ResponseEntity.ok(mapToResponse(updatedQuestion));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable UUID id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    private ComprehensionQuestionResponse mapToResponse(ComprehensionQuestion q) {
        return new ComprehensionQuestionResponse(q.getId(), q.getDisplayOrder(), q.getQuestionText(),
                q.getExpectedAnswer());
    }
}
