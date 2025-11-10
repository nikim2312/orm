package com.example.lms.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateAssignmentRequest(
        @NotNull Long lessonId,
        @NotBlank String title,
        String description,
        Instant deadline
) {}

public record SubmitAssignmentRequest(@NotNull Long studentId, @NotBlank String content) {}