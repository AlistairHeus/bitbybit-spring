package com.nicosoftware.bitbybit.entities.assessment.readingsession.application;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.nicosoftware.bitbybit.common.exception.ResourceNotFoundException;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.ReadingContentRepository;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContent;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.domain.ReadingSessionRepository;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.domain.model.ReadingSession;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.infrastructure.storage.AudioStorageStrategy;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.presentation.dto.CreateReadingSessionRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReadingSessionService {

    private final ReadingSessionRepository readingSessionRepository;
    private final ReadingContentRepository readingContentRepository;
    private final AudioStorageStrategy storageStrategy;

    @Transactional
    public void collectReadingData(MultipartFile audioFile, CreateReadingSessionRequest request) {
        String savedPath = storageStrategy.store(audioFile, request.sessionId());

        if (request == null || request.readingContentId() == null) {
            throw new ResourceNotFoundException("Reading content ID must not be null when collecting reading session data.");
        }
        ReadingContent content = readingContentRepository.findById(request.readingContentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Reading content not found with ID: " + request.readingContentId()));

        ReadingSession session = new ReadingSession();
        session.setSessionId(request.sessionId());
        session.setTimestamp(request.timestamp());
        session.setLanguage(request.language());
        session.setContentType(request.contentType());
        session.setAudioSavePath(savedPath);
        session.setReadingContent(content);

        if (request.items() != null) {
            request.items()
                    .forEach(item -> session.addItem(item.textItem(), item.startTime(), item.endTime()));
        }

        readingSessionRepository.save(session);

    }

    @Transactional(readOnly = true)
    public Optional<ReadingSession> getBySessionId(UUID sessionId) {
        return readingSessionRepository.findBySessionId(sessionId);
    }

    @Transactional(readOnly = true)
    public Page<ReadingSession> getAllSessions(Pageable pageable) {
        return readingSessionRepository.findAll(pageable);
    }
}
