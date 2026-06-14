package com.ntu.planner.dto;

import com.ntu.planner.enums.GeneralEducationDimension;
import java.util.List;

public record ValidationResultDto(
        boolean valid,
        List<String> errors,
        List<String> warnings,
        int totalCredits,
        List<String> missingRequiredCourses,
        List<GeneralEducationDimension> missingGeneralEducationDimensions
) {
}
