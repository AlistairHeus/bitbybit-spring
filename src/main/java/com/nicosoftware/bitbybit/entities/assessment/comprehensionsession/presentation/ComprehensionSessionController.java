package com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.presentation;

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
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.application.ComprehensionSessionService;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.domain.model.ComprehensionSession;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.presentation.dto.ComprehensionAttemptResponse;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.presentation.dto.ComprehensionSessionResponse;
import com.nicosoftware.bitbybit.entities.assessment.comprehensionsession.presentation.dto.CreateComprehensionSessionRequest;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/collect-comprehension-data")
public class ComprehensionSessionController {

    private final ComprehensionSessionService sessionService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ComprehensionSessionResponse> collectData(
            @RequestPart("session_data") CreateComprehensionSessionRequest request,
            MultipartHttpServletRequest servletRequest) {

        try {
            ComprehensionSession session = sessionService.collectSessionData(request, servletRequest.getFileMap());
            return ResponseEntity.ok(mapToResponse(session));
        } catch (Exception e) {
            System.err.println("=== COMPREHENSION DATA COLLECTION FAILED ===");
            e.printStackTrace();
            throw e;
        }
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<ComprehensionSessionResponse> getBySessionId(@PathVariable UUID sessionId) {
        return sessionService.findBySessionIdOptional(sessionId)
                .map(session -> ResponseEntity.ok(mapToResponse(session)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{sessionId}/audio/{itemIndex}")
    public ResponseEntity<Resource> getAudio(@PathVariable UUID sessionId, @PathVariable Integer itemIndex) {
        return sessionService.findBySessionIdOptional(sessionId)
                .flatMap(session -> session.getAttempts().stream()
                        .filter(a -> a.getItemIndex().equals(itemIndex) && a.getAudioSavePath() != null)
                        .findFirst())
                .map(attempt -> {
                    Path path = Paths.get(attempt.getAudioSavePath());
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

    @GetMapping
    public ResponseEntity<Page<ComprehensionSessionResponse>> getAll(
            @PageableDefault(size = 20, sort = "timestamp") Pageable pageable) {
        Page<ComprehensionSessionResponse> sessions = sessionService.getAllSessions(pageable)
                .map(this::mapToResponse);
        return ResponseEntity.ok(sessions);
    }

    private ComprehensionSessionResponse mapToResponse(ComprehensionSession session) {
        var attemptResponses = session.getAttempts().stream()
                .map(a -> new ComprehensionAttemptResponse(
                        a.getId(),
                        a.getQuestionId(),
                        a.getItemIndex(),
                        a.getQuestionText(),
                        a.getSpokenTranscript(),
                        a.getIsCorrect(),
                        a.getScore(),
                        a.getAiFeedback(),
                        a.getAudioSavePath() != null ? "/api/collect-comprehension-data/" + session.getSessionId() + "/audio/" + a.getItemIndex() : null))
                .toList();

        return new ComprehensionSessionResponse(
                session.getId(),
                session.getSessionId(),
                session.getTimestamp(),
                session.getComprehensionType(),
                session.getComprehensionGroup().getId(),
                session.getComprehensionGroup().getTitle(),
                session.getLanguage(),
                attemptResponses);
    }
}
