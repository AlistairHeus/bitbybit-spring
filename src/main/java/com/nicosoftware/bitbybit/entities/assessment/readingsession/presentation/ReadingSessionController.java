package com.nicosoftware.bitbybit.entities.assessment.readingsession.presentation;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.nicosoftware.bitbybit.entities.assessment.readingsession.application.ReadingSessionService;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.domain.model.ReadingSession;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.presentation.dto.CreateReadingSessionRequest;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.presentation.dto.ReadingSessionItemResponse;
import com.nicosoftware.bitbybit.entities.assessment.readingsession.presentation.dto.ReadingSessionResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/collect-reading-data")
public class ReadingSessionController {

    private final ReadingSessionService readingSessionService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> collectReadingData(@RequestPart("audio") MultipartFile audio,
            @RequestPart("session_data") CreateReadingSessionRequest request) {

        readingSessionService.collectReadingData(audio, request);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<ReadingSessionResponse> getBySessionId(@PathVariable UUID sessionId) {

        return readingSessionService.getBySessionId(sessionId)
                .map(session -> ResponseEntity.ok(mapToResponse(session)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{sessionId}/audio")
    public ResponseEntity<Resource> getAudio(@PathVariable UUID sessionId) {
        return readingSessionService.getBySessionId(sessionId)
                .map(session -> {
                    Path path = Paths.get(session.getAudioSavePath());
                    Resource resource = new FileSystemResource(path);
                    if (!resource.exists()) {
                        return ResponseEntity.notFound().<Resource>build();
                    }
                    return ResponseEntity.ok()
                            .header("Content-Type", "audio/wav")
                            .body(resource);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping()
    public ResponseEntity<Page<ReadingSessionResponse>> getAllSessions(
            @RequestParam(required = false) UUID readingContentId,
            @PageableDefault(size = 20, sort = "timestamp") Pageable pageable) {

        Page<ReadingSessionResponse> sessions = readingSessionService.getAllSessions(pageable)
                .map(this::mapToResponse);

        return ResponseEntity.ok(sessions);
    }

    private ReadingSessionResponse mapToResponse(ReadingSession session) {
        var itemResponses = session.getItems().stream()
                .map(item -> new ReadingSessionItemResponse(
                        item.getId(),
                        item.getTextItem(),
                        item.getStartTime(),
                        item.getEndTime()))
                .toList();

        return new ReadingSessionResponse(
                session.getId(),
                session.getSessionId(),
                session.getTimestamp(),
                session.getLanguage(),
                session.getContentType(),
                session.getReadingContent().getId(),
                session.getAudioSavePath(),
                itemResponses);
    }
}
