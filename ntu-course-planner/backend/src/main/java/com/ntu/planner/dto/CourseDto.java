package com.ntu.planner.dto;

import com.ntu.planner.enums.CourseCategory;
import com.ntu.planner.enums.GeneralEducationDimension;
import com.ntu.planner.enums.SemesterOffered;
import java.util.List;
import java.util.Set;

public record CourseDto(
        String code,
        String title,
        CourseCategory category,
        GeneralEducationDimension generalEducationDimension,
        int credits,
        SemesterOffered semesterOffered,
        String description,
        boolean blocked,
        String blockingReason,
        Set<String> prerequisiteCodes,
        List<TimeSlotDto> timeSlots
) {
}
