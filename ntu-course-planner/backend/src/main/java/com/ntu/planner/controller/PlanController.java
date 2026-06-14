package com.ntu.planner.controller;

import com.ntu.planner.dto.GeneratePlanRequestDto;
import com.ntu.planner.dto.MoveCourseRequestDto;
import com.ntu.planner.dto.PlanResponseDto;
import com.ntu.planner.dto.ScheduleDto;
import com.ntu.planner.service.SchedulePlannerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/plans")
public class PlanController {
    private final SchedulePlannerService schedulePlannerService;

    public PlanController(SchedulePlannerService schedulePlannerService) {
        this.schedulePlannerService = schedulePlannerService;
    }

    @GetMapping("/empty")
    public ScheduleDto emptySchedule(@RequestParam(defaultValue = "1") Long studentId) {
        return schedulePlannerService.emptyEightSemesterSchedule(studentId);
    }

    @PostMapping("/generate")
    public PlanResponseDto generate(@RequestBody GeneratePlanRequestDto request) {
        return schedulePlannerService.generatePlan(request);
    }

    @PostMapping("/validate")
    public PlanResponseDto validate(@RequestBody ScheduleDto schedule) {
        return schedulePlannerService.validatePlan(schedule);
    }

    @PutMapping("/move-course")
    public PlanResponseDto moveCourse(@RequestBody MoveCourseRequestDto request) {
        return schedulePlannerService.moveCourse(request);
    }
}
