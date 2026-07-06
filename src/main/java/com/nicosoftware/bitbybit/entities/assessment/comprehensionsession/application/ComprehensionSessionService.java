package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.application;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.nicosoftware.bitbybit.common.exception.ResourceNotFoundException;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroup;
import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroupRepository;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain.ComprehensionSessionRepository;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain.model.ComprehensionAttemptItem;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain.model.ComprehensionSession;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.infrastructure.ai.ComprehensionAiResponse;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.infrastructure.ai.ComprehensionEvaluationClient;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.infrastructure.storage.ComprehensionAudioStorage;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.presentation.dto.CreateComprehensionSessionRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComprehensionSessionService {

    private final ComprehensionSessionRepository sessionRepository;
    private final ComprehensionGroupRepository groupRepository;
    private final ComprehensionAudioStorage audioStorage;
    private final ComprehensionEvaluationClient evaluationClient;

    @Transactional
    public ComprehensionSession collectSessionData(CreateComprehensionSessionRequest request,
            Map<String, MultipartFile> files) {

        if (request == null || request.comprehensionGroupId() == null) {
            throw new ResourceNotFoundException("Comprehension group ID must not be null when collecting comprehension session data.");
        }
        ComprehensionGroup group = groupRepository.findById(request.comprehensionGroupId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Comprehension group not found with ID: " + request.comprehensionGroupId()));

        ComprehensionSession session = new ComprehensionSession();
        session.setSessionId(request.sessionId());
        session.setTimestamp(request.timestamp());
        session.setComprehensionType(request.comprehensionType());
        session.setComprehensionGroup(group);
        session.setLanguage(request.language() != null ? request.language() : group.getLanguage());

        if (request.attempts() != null) {
            for (var attemptDto : request.attempts()) {
                ComprehensionAttemptItem item = new ComprehensionAttemptItem();
                item.setQuestionId(attemptDto.questionId());
                item.setItemIndex(attemptDto.itemIndex());
                item.setQuestionText(attemptDto.questionText());

                // Find audio file matching index e.g. "audio_0"
                MultipartFile audioFile = files != null ? files.get("audio_" + attemptDto.itemIndex()) : null;
                if (audioFile != null && !audioFile.isEmpty()) {
                    String savedPath = audioStorage.store(audioFile, request.sessionId(), attemptDto.itemIndex());
                    item.setAudioSavePath(savedPath);

                    // Perform synchronous AI evaluation if transcript not pre-supplied
                    if (attemptDto.spokenTranscript() == null || attemptDto.spokenTranscript().isBlank()) {
                        String expectedAnswer = group.getQuestions().stream()
                                .filter(q -> q != null && q.getId() != null
                                        && q.getId().equals(attemptDto.questionId()))
                                .map(q -> q.getExpectedAnswer())
                                .findFirst()
                                .orElse("Key concepts related to the question.");

                        Path path = Paths.get(savedPath);
                        Resource audioRes = new FileSystemResource(path);
                        String evalLang = session.getLanguage() != null ? session.getLanguage().name().toLowerCase()
                                : "en";
                        ComprehensionAiResponse aiRes = evaluationClient.evaluate(audioRes, attemptDto.questionText(),
                                expectedAnswer, evalLang);

                        item.setSpokenTranscript(aiRes.spokenTranscript());
                        item.setIsCorrect(aiRes.isCorrect());
                        item.setScore(aiRes.score());
                        item.setAiFeedback(aiRes.aiFeedback());
                    } else {
                        item.setSpokenTranscript(attemptDto.spokenTranscript());
                        item.setIsCorrect(attemptDto.isCorrect());
                        item.setScore(attemptDto.score());
                        item.setAiFeedback(attemptDto.aiFeedback());
                    }
                } else {
                    // Skipped question / No audio recorded
                    item.setSpokenTranscript("Skipped / No audio recorded");
                    item.setIsCorrect(false);
                    item.setScore(0.0);
                    item.setAiFeedback("No spoken answer was provided for this question.");
                }

                session.addAttempt(item);
            }
        }

        return sessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public ComprehensionSession getBySessionId(UUID sessionId) {
        return sessionRepository.findBySessionId(sessionId).orElseThrow(
                () -> new ResourceNotFoundException("Comprehension session not found with ID: " + sessionId));
    }

    @Transactional(readOnly = true)
    public Optional<ComprehensionSession> findBySessionIdOptional(UUID sessionId) {
        return sessionRepository.findBySessionId(sessionId);
    }

    @Transactional(readOnly = true)
    public Page<ComprehensionSession> getAllSessions(Pageable pageable) {
        return sessionRepository.findAll(pageable);
    }
}
