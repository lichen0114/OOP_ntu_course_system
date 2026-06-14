package com.ntu.planner.service;

import com.ntu.planner.dto.CourseDto;
import com.ntu.planner.dto.PreferenceDto;
import com.ntu.planner.dto.ScheduleDto;
import java.util.List;

public interface AiScheduleService {
    ScheduleDto generateSchedule(Long studentId, List<CourseDto> courses, PreferenceDto preference, String note);
}
