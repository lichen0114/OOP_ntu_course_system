package com.ntu.planner.dto;

import com.ntu.planner.enums.GeneralEducationDimension;
import java.util.List;
import java.util.Set;

public record GraduationProgressDto(
        int completedCredits,
        int wishlistCredits,
        int requiredCourseCount,
        int completedRequiredCourseCount,
        List<String> missingRequiredCourses,
        Set<GeneralEducationDimension> completedGeneralEducationDimensions,
        List<GeneralEducationDimension> missingGeneralEducationDimensions
) {
}
