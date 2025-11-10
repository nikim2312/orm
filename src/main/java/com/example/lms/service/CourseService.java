package com.example.lms.service;

import com.example.lms.entity.*;
import com.example.lms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final TagRepository tagRepository;

    @Transactional
    public Course createCourse(String title, String description, Long categoryId, Long teacherId, List<String> tagNames) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category not found: " + categoryId));
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new NotFoundException("Teacher not found: " + teacherId));
        if (teacher.getRole() != Role.INSTRUCTOR && teacher.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Teacher must have role INSTRUCTOR or ADMIN");
        }
        Course c = Course.builder().title(title).description(description).category(category).teacher(teacher).build();
        if (tagNames != null) {
            var tags = tagNames.stream()
                    .map(name -> tagRepository.findByName(name).orElseGet(() -> tagRepository.save(Tag.builder().name(name).build())))
                    .collect(Collectors.toSet());
            c.setTags(tags);
        }
        return courseRepository.save(c);
    }

    @Transactional
    public Module addModule(Long courseId, String title) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found: " + courseId));
        Module m = Module.builder().course(course).title(title).build();
        return moduleRepository.save(m);
    }

    @Transactional
    public Lesson addLesson(Long moduleId, String title, String content) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new NotFoundException("Module not found: " + moduleId));
        Lesson l = Lesson.builder().module(module).title(title).content(content).build();
        return lessonRepository.save(l);
    }

    @Transactional(readOnly = true)
    public Course getCourse(Long id) {
        // Will use transactional to safely access lazy collections if needed
        return courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course not found: " + id));
    }

    @Transactional
    public void enrollStudent(Long courseId, Long studentId) {
        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) return;
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found: " + courseId));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("User not found: " + studentId));
        if (student.getRole() != Role.STUDENT) {
            throw new IllegalArgumentException("Only STUDENT can enroll");
        }
        Enrollment e = Enrollment.builder()
                .course(course).student(student)
                .enrolledAt(Instant.now()).status("ACTIVE").build();
        enrollmentRepository.save(e);
    }
}