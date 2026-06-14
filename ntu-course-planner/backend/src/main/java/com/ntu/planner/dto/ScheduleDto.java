package com.ntu.planner.dto;

import java.util.List;

public record ScheduleDto(Long studentId, List<SemesterPlanDto> semesters) {
}
