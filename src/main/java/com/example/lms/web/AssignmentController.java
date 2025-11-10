package com.example.lms.web;

import com.example.lms.entity.Assignment;
import com.example.lms.entity.Submission;
import com.example.lms.service.AssignmentService;
import com.example.lms.web.dto.CreateAssignmentRequest;
import com.example.lms.web.dto.SubmitAssignmentRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AssignmentController {
    private final AssignmentService assignmentService;

    @PostMapping("/assignments")
    public Assignment create(@RequestBody @Valid CreateAssignmentRequest req) {
        return assignmentService.createAssignment(req.lessonId(), req.title(), req.description(), req.deadline());
    }

    @PostMapping("/assignments/{id}/submit")
    public Submission submit(@PathVariable Long id, @RequestBody @Valid SubmitAssignmentRequest req) {
        return assignmentService.submitAssignment(id, req.studentId(), req.content());
    }

    @GetMapping("/users/{id}/assignments")
    public List<Submission> mySubmissions(@PathVariable Long id) {
        return assignmentService.getSubmissionsByStudent(id);
    }
}