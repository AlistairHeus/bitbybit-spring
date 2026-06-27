package com.nicosoftware.bitbybit.entities.assessment.reading.infrastructure.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.ReadingContentRepository;
import com.nicosoftware.bitbybit.entities.assessment.reading.domain.model.ReadingContent;
import com.nicosoftware.bitbybit.entities.assessment.reading.presentation.dto.ReadingContentQueryParams;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ReadingContentRepositoryImpl implements ReadingContentRepository {

    private final JpaReadingContentRepository jpaRepository;

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }


    @Override
    public Optional<ReadingContent> findById(UUID id) {
        return jpaRepository.findById(id);
    }

    @Override
    public Page<ReadingContent> findAllByFilters(ReadingContentQueryParams params,
            Pageable pageable) {
        Specification<ReadingContent> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Dynamic Text Search (checks title or description)
            if (params.search() != null && !params.search().isBlank()) {
                String searchPattern = "%" + params.search().trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("title")),
                                searchPattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("description")),
                                searchPattern)));
            }

            // 2. Strict Category / Enum Matching
            if (params.contentType() != null) {
                predicates
                        .add(criteriaBuilder.equal(root.get("contentType"), params.contentType()));
            }

            if (params.language() != null) {
                predicates.add(criteriaBuilder.equal(root.get("language"), params.language()));
            }

            if (params.grade() != null) {
                predicates.add(criteriaBuilder.equal(root.get("grade"), params.grade()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        return jpaRepository.findAll(spec, pageable);
    }


    @Override
    public ReadingContent save(ReadingContent readingContent) {
        return jpaRepository.save(readingContent);
    }



    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }


}
