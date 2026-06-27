package com.nicosoftware.bitbybit.entities.assessment.readingsession.domain.model;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "reading_session_items")
@Getter
@Setter
public class ReadingSessionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "text_item", nullable = false)
    private String textItem;
    @Column(name = "start_time", nullable = false)
    private Double startTime;
    @Column(name = "end_time", nullable = false)
    private Double endTime;

    @ManyToOne
    @JoinColumn(name = "reading_session_id", nullable = false)
    private ReadingSession readingSession;

}
