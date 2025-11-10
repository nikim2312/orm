package com.example.lms.web;

import com.example.lms.entity.Course;
import com.example.lms.entity.Lesson;
import com.example.lms.entity.Module;
import com.example.lms.service.CourseService;
import com.example.lms.web.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService courseService;

    @PostMapping("/courses")
    public CourseResponse createCourse(@RequestBody @Valid CreateCourseRequest req) {
        Course course = courseService.createCourse(req.title(), req.description(), req.categoryId(), req.teacherId(), req.tags());
        return toResponse(courseService.getCourse(course.getId()));
    }

    @GetMapping("/courses/{id}")
    public CourseResponse getCourse(@PathVariable Long id) {
        return toResponse(courseService.getCourse(id));
    }

    @PostMapping("/courses/{id}/enroll")
    public void enroll(@PathVariable Long id, @RequestParam("user") Long userId) {
        courseService.enrollStudent(id, userId);
    }

    @PostMapping("/courses/{id}/modules")
    public ModuleResponse addModule(@PathVariable Long id, @RequestBody @Valid CreateModuleRequest req) {
        Module m = courseService.addModule(id, req.title());
        return new ModuleResponse(m.getId(), m.getTitle(), null);
    }

    @PostMapping("/modules/{id}/lessons")
    public LessonResponse addLesson(@PathVariable Long id, @RequestBody @Valid AddLessonRequest req) {
        Lesson l = courseService.addLesson(id, req.title(), req.content());
        return new LessonResponse(l.getId(), l.getTitle());
    }

    private CourseResponse toResponse(Course c) {
        return new CourseResponse(
                c.getId(), c.getTitle(), c.getDescription(),
                c.getCategory() != null ? c.getCategory().getName() : null,
                c.getTeacher() != null ? c.getTeacher().getName() : null,
                c.getModules().stream().map(m -> new ModuleResponse(
                        m.getId(), m.getTitle(),
                        m.getLessons().stream().map(l -> new LessonResponse(l.getId(), l.getTitle())).collect(Collectors.toList())
                )).collect(Collectors.toList())
        );
    }
}