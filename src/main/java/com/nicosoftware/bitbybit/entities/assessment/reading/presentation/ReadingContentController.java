package com.nicosoftware.bitbybit.entities.assessment.reading.presentation;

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
import com.nicosoftware.bitbybit.entities.assessment.reading.application.ReadingContentService;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContent;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.CreateReadingContentRequest;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.ReadingContentItemResponse;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.ReadingContentQueryParams;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.ReadingContentResponse;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.UpdateReadingContentRequest;
import lombok.RequiredArgsConstructor;


@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/reading-contents")
@RequiredArgsConstructor
public class ReadingContentController {

        private final ReadingContentService readingContentService;

        @GetMapping("/{id}")
        public ResponseEntity<ReadingContentResponse> getReadingContentById(@PathVariable UUID id) {
                ReadingContent content = readingContentService.getReadingContentById(id);
                return ResponseEntity.ok(mapToResponse(content));
        }

        @GetMapping
        public ResponseEntity<Page<ReadingContentResponse>> getReadingContents(
                        ReadingContentQueryParams queryParams,
                        @PageableDefault(page = 0, size = 20, sort = "createdAt",
                                        direction = Sort.Direction.ASC) Pageable pageable) {

                Page<ReadingContent> domainPage = readingContentService
                                .getReadingContentsByFilter(queryParams, pageable);
                Page<ReadingContentResponse> responsePage = domainPage.map(this::mapToResponse);
                return ResponseEntity.ok(responsePage);
        }

        @PostMapping
        public ResponseEntity<ReadingContentResponse> createReadingContent(
                        @RequestBody CreateReadingContentRequest request) {
                ReadingContent content = new ReadingContent();
                content.updateDetails(request.title(), request.description(), request.contentType(),
                                request.language(), request.rawText(), request.grade());

                if (request.items() != null) {
                        request.items().forEach(item -> content.addItem(item.text(),
                                        item.accepted(), item.rejected()));
                }

                ReadingContent savedContent = readingContentService.createReadingContent(content);
                return new ResponseEntity<>(mapToResponse(savedContent), HttpStatus.CREATED);
        }

        @PutMapping("/{id}")
        public ResponseEntity<ReadingContentResponse> updateReadingContent(@PathVariable UUID id,
                        @RequestBody UpdateReadingContentRequest request) {

                ReadingContent updatedContent =
                                readingContentService.updateReadingContent(id, request);
                return ResponseEntity.ok(mapToResponse(updatedContent));
        }


        @DeleteMapping("/{id}")
        public ResponseEntity<Void> deleteReadingContent(@PathVariable UUID id) {
                readingContentService.deleteReadingContent(id);
                return ResponseEntity.noContent().build();
        }



        private ReadingContentResponse mapToResponse(ReadingContent content) {
                var itemResponses = content.getItems().stream()
                                .map(item -> new ReadingContentItemResponse(item.getId(),
                                                item.getDisplayOrder(), item.getText(),
                                                item.getAccepted(), item.getRejected()))
                                .toList();

                return new ReadingContentResponse(content.getId(), content.getTitle(),
                                content.getDescription(), content.getContentType(),
                                content.getLanguage(), content.getRawText(), content.getGrade(),
                                itemResponses);
        }
}
