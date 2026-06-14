package com.ntu.planner.dto;

import com.ntu.planner.enums.Term;
import java.util.List;

public record SemesterPlanDto(
        Integer year,
        Term term,
        List<String> courseCodes,
        List<CourseDto> courses,
        Integer totalCredits
) {
}
