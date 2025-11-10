package com.example.lms.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateCourseRequest(
        @NotBlank String title,
        String description,
        @NotNull Long categoryId,
        @NotNull Long teacherId,
        List<String> tags
) {}

public record CreateModuleRequest(@NotBlank String title) {}

public record AddLessonRequest(@NotBlank String title, String content) {}

public record CourseResponse(Long id, String title, String description, String category, String teacher, List<ModuleResponse> modules) {}
public record ModuleResponse(Long id, String title, List<LessonResponse> lessons) {}
public record LessonResponse(Long id, String title) {}