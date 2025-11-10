package com.example.lms;

import com.example.lms.entity.*;
import com.example.lms.repository.CategoryRepository;
import com.example.lms.repository.CourseRepository;
import com.example.lms.repository.UserRepository;
import com.example.lms.service.AssignmentService;
import com.example.lms.service.CourseService;
import com.example.lms.service.QuizService;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
        "spring.jpa.open-in-view=false" // специально выключаем, чтобы проверить ленивую загрузку
})
class IntegrationTests {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16")
            .withDatabaseName("lms_test")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
        r.add("spring.jpa.hibernate.ddl-auto", () -> "update");
    }

    @Autowired UserRepository userRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired CourseService courseService;
    @Autowired AssignmentService assignmentService;
    @Autowired QuizService quizService;
    @Autowired CourseRepository courseRepository;

    @Test
    void crudAndLazyTests() {
        User teacher = userRepository.save(User.builder().name("T").email("t@x").role(Role.INSTRUCTOR).build());
        User student = userRepository.save(User.builder().name("S").email("s@x").role(Role.STUDENT).build());
        Category cat = categoryRepository.save(Category.builder().name("DB").build());

        var course = courseService.createCourse("C1","desc", cat.getId(), teacher.getId(), List.of("tag1"));
        var m = courseService.addModule(course.getId(), "M1");
        var l = courseService.addLesson(m.getId(), "L1", "content");
        courseService.enrollStudent(course.getId(), student.getId());

        var a = assignmentService.createAssignment(l.getId(), "A1","", Instant.now().plusSeconds(3600));
        var s = assignmentService.submitAssignment(a.getId(), student.getId(), "Ans");
        assignmentService.gradeSubmission(s.getId(), 100, "OK");

        var quiz = quizService.createSimpleQuizForModule(m.getId(), "Q1",
                Map.of("Q?", List.of(new QuizService.OptionDTO("A", true), new QuizService.OptionDTO("B", false))));
        var res = quizService.takeQuiz(quiz.getId(), student.getId(), Map.of(
                quiz.getQuestions().get(0).getId(), quiz.getQuestions().get(0).getOptions().get(0).getId()
        ));
        Assertions.assertEquals(1, res.getScore());

        // Проверяем ленивую загрузку: без сессии должен быть LazyInitializationException
        Course detached = courseRepository.findById(course.getId()).orElseThrow();
        // имитируем отрыв от сессии: в тесте транзакции нет, open-in-view=false
        Assertions.assertThrows(LazyInitializationException.class, () -> detached.getModules().size());
    }
}