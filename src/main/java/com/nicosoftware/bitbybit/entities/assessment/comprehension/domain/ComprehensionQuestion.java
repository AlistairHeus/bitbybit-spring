package com.nicosoftware.bitbybit.entities.assessment.comprehension.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "comprehension_questions")
@Getter
@Setter
public class ComprehensionQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder;
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;
    @Column(name = "expected_answer", nullable = false, columnDefinition = "TEXT")
    private String expectedAnswer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "comprehension_group_id", nullable = false)
    private ComprehensionGroup comprehensionGroup;
}
