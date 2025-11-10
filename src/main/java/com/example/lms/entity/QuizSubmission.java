package com.example.lms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(indexes = {
        @Index(name = "idx_quizsubmission_student", columnList = "student_id"),
        @Index(name = "idx_quizsubmission_quiz", columnList = "quiz_id")
})
public class QuizSubmission {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="quiz_id", nullable = false)
    private Quiz quiz;

    @Column(nullable = false) private int score;
    @Column(nullable = false) private int total;
    @Column(nullable = false) private boolean passed;

    @Column(nullable = false) private Instant submittedAt;
}