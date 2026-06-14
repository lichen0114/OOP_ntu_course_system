package com.ntu.planner.service;

import com.ntu.planner.dto.CourseDto;
import com.ntu.planner.dto.TimeSlotDto;
import com.ntu.planner.entity.Course;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CourseMapper {
    public CourseDto toDto(Course course) {
        List<TimeSlotDto> timeSlots = course.getTimeSlots().stream()
                .map(slot -> new TimeSlotDto(slot.getDayOfWeek(), slot.getStartTime(), slot.getEndTime()))
                .toList();

        return new CourseDto(
                course.getCode(),
                course.getTitle(),
                course.getCategory(),
                course.getGeneralEducationDimension(),
                course.getCredits(),
                course.getSemesterOffered(),
                course.getDescription(),
                course.isBlocked(),
                course.getBlockingReason(),
                course.getPrerequisiteCodes(),
                timeSlots);
    }
}
