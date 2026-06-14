package com.ntu.planner.dto;

public record MoveCourseRequestDto(
        Long studentId,
        String courseCode,
        SemesterRefDto sourceSemester,
        SemesterRefDto targetSemester,
        ScheduleDto schedule
) {
}
