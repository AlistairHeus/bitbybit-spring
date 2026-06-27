package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.application;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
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
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.infrastructure.storage.ComprehensionAudioStorage;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.presentation.dto.CreateComprehensionSessionRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ComprehensionSessionService {

    private final ComprehensionSessionRepository sessionRepository;
    private final ComprehensionGroupRepository groupRepository;
    private final ComprehensionAudioStorage audioStorage;

    @Transactional
    public ComprehensionSession collectSessionData(CreateComprehensionSessionRequest request,
            Map<String, MultipartFile> files) {

        ComprehensionGroup group = groupRepository.findById(request.comprehensionGroupId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Comprehension group not found with ID: " + request.comprehensionGroupId()));

        ComprehensionSession session = new ComprehensionSession();
        session.setSessionId(request.sessionId());
        session.setTimestamp(request.timestamp());
        session.setComprehensionType(request.comprehensionType());
        session.setComprehensionGroup(group);

        if (request.attempts() != null) {
            for (var attemptDto : request.attempts()) {
                ComprehensionAttemptItem item = new ComprehensionAttemptItem();
                item.setQuestionId(attemptDto.questionId());
                item.setItemIndex(attemptDto.itemIndex());
                item.setQuestionText(attemptDto.questionText());
                item.setSpokenTranscript(attemptDto.spokenTranscript());
                item.setIsCorrect(attemptDto.isCorrect());
                item.setScore(attemptDto.score());
                item.setAiFeedback(attemptDto.aiFeedback());

                // Find audio file matching index e.g. "audio_0"
                MultipartFile audioFile = files.get("audio_" + attemptDto.itemIndex());
                if (audioFile != null && !audioFile.isEmpty()) {
                    String savedPath = audioStorage.store(audioFile, request.sessionId(), attemptDto.itemIndex());
                    item.setAudioSavePath(savedPath);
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
