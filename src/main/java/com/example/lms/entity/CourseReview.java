package com.example.lms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(uniqueConstraints = @UniqueConstraint(name="uc_course_review_unique", columnNames = {"student_id","course_id"}))
public class CourseReview {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="course_id", nullable = false)
    private Course course;

    @Column(nullable = false) private int rating; // 1..5
    @Column(length = 2000) private String comment;

    @Column(nullable = false) private Instant createdAt;
}