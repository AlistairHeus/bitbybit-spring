package com.nicosoftware.bitbybit.entities.assessment.reading.application;

import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nicosoftware.bitbybit.common.exception.ResourceNotFoundException;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.ReadingContentItemRepository;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.ReadingContentRepository;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContent;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentItem;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.CreateReadingContentItemRequest;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.UpdateReadingContentItemRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReadingContentItemService {

    private final ReadingContentItemRepository itemRepository;
    private final ReadingContentRepository contentRepository;

    @Transactional(readOnly = true)
    public ReadingContentItem getItemById(UUID id) {
        return itemRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Reading content item not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<ReadingContentItem> getItemsByReadingContentId(UUID readingContentId) {
        if (!contentRepository.existsById(readingContentId)) {
            throw new ResourceNotFoundException("Reading content not found with ID: " + readingContentId);
        }
        return itemRepository.findAllByReadingContentIdOrderByDisplayOrderAsc(readingContentId);
    }

    @Transactional
    public ReadingContentItem createItem(CreateReadingContentItemRequest request) {
        ReadingContent parent = contentRepository.findById(request.readingContentId()).orElseThrow(
                () -> new ResourceNotFoundException("Reading content not found with ID: " + request.readingContentId()));

        ReadingContentItem item = new ReadingContentItem();
        item.setReadingContent(parent);
        item.setText(request.text());
        item.setMediaUrl(request.mediaUrl());
        item.setAccepted(request.accepted());
        item.setRejected(request.rejected());
        
        int displayOrder = request.displayOrder() != null ? request.displayOrder() : (parent.getItems().size() + 1);
        item.setDisplayOrder(displayOrder);

        return itemRepository.save(item);
    }

    @Transactional
    public ReadingContentItem updateItem(UUID id, UpdateReadingContentItemRequest request) {
        ReadingContentItem item = getItemById(id);

        if (request.text() != null) {
            item.setText(request.text());
        }
        if (request.mediaUrl() != null) {
            item.setMediaUrl(request.mediaUrl());
        }
        if (request.accepted() != null) {
            item.setAccepted(request.accepted());
        }
        if (request.rejected() != null) {
            item.setRejected(request.rejected());
        }
        if (request.displayOrder() != null) {
            item.setDisplayOrder(request.displayOrder());
        }

        return itemRepository.save(item);
    }

    @Transactional
    public void deleteItem(UUID id) {
        if (!itemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reading content item not found with ID: " + id);
        }
        itemRepository.deleteById(id);
    }
}
