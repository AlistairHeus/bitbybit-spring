package com.nicosoftware.bitbybit.entities.assessment.reading.presentation;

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
import com.nicosoftware.bitbybit.entities.assessment.reading.application.ReadingContentItemService;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentItem;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.CreateReadingContentItemRequest;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.ReadingContentItemResponse;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.UpdateReadingContentItemRequest;
import lombok.RequiredArgsConstructor;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/reading-content-items")
@RequiredArgsConstructor
public class ReadingContentItemController {

    private final ReadingContentItemService itemService;

    @GetMapping("/{id}")
    public ResponseEntity<ReadingContentItemResponse> getItemById(@PathVariable UUID id) {
        ReadingContentItem item = itemService.getItemById(id);
        return ResponseEntity.ok(mapToResponse(item));
    }

    @GetMapping
    public ResponseEntity<List<ReadingContentItemResponse>> getItemsByReadingContentId(
            @RequestParam UUID readingContentId) {
        List<ReadingContentItem> items = itemService.getItemsByReadingContentId(readingContentId);
        List<ReadingContentItemResponse> responses = items.stream().map(this::mapToResponse).toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<ReadingContentItemResponse> createItem(
            @RequestBody CreateReadingContentItemRequest request) {
        ReadingContentItem item = itemService.createItem(request);
        return new ResponseEntity<>(mapToResponse(item), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReadingContentItemResponse> updateItem(@PathVariable UUID id,
            @RequestBody UpdateReadingContentItemRequest request) {
        ReadingContentItem updatedItem = itemService.updateItem(id, request);
        return ResponseEntity.ok(mapToResponse(updatedItem));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteItem(@PathVariable UUID id) {
        itemService.deleteItem(id);
        return ResponseEntity.noContent().build();
    }

    private ReadingContentItemResponse mapToResponse(ReadingContentItem item) {
        return new ReadingContentItemResponse(item.getId(), item.getDisplayOrder(), item.getText(),
                item.getMediaUrl(), item.getAccepted(), item.getRejected());
    }
}
