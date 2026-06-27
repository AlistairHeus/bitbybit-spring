package com.nicosoftware.bitbybit.entities.assessment.comprehension.infrastructure;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nicosoftware.bitbybit.entities.assessment.comprehension.domain.ComprehensionGroup;

public interface JpaComprehensionGroupRepository extends JpaRepository<ComprehensionGroup, UUID> {

}
