package com.nicosoftware.bitbybit.entities.assessment.reading.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.ReadingContentItemRepository;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContentItem;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ReadingContentItemRepositoryImpl implements ReadingContentItemRepository {

    private final JpaReadingContentItemRepository jpaRepository;

    @Override
    public Optional<ReadingContentItem> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    @Override
    public List<ReadingContentItem> findAllByReadingContentIdOrderByDisplayOrderAsc(UUID readingContentId) {
        return jpaRepository.findAllByReadingContentIdOrderByDisplayOrderAsc(readingContentId);
    }

    @Override
    public ReadingContentItem save(ReadingContentItem item) {
        return jpaRepository.save(item);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
