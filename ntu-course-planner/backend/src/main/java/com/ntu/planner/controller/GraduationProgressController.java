package com.ntu.planner.controller;

import com.ntu.planner.dto.GraduationProgressDto;
import com.ntu.planner.service.GraduationProgressService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students/{studentId}/graduation-progress")
public class GraduationProgressController {
    private final GraduationProgressService graduationProgressService;

    public GraduationProgressController(GraduationProgressService graduationProgressService) {
        this.graduationProgressService = graduationProgressService;
    }

    @GetMapping
    public GraduationProgressDto getProgress(@PathVariable Long studentId) {
        return graduationProgressService.getProgress(studentId);
    }
}
