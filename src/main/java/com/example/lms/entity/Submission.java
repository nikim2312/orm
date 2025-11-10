package com.example.lms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(uniqueConstraints = @UniqueConstraint(name="uc_submission_unique", columnNames = {"assignment_id","student_id"}))
public class Submission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="student_id", nullable = false)
    private User student;

    @Column(length = 8000)
    private String content;

    @Column(nullable = false)
    private Instant submittedAt;

    private Integer grade;
    private String comment;
}