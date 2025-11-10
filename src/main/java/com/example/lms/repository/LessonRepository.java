package com.example.lms.repository;

import com.example.lms.entity.Lesson;
import com.example.lms.entity.LessonResource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
}

interface LessonResourceRepository extends JpaRepository<LessonResource, Long> { }