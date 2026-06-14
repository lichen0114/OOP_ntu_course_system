package com.ntu.planner.service;

import com.ntu.planner.dto.CourseDto;
import com.ntu.planner.entity.Course;
import com.ntu.planner.enums.CourseCategory;
import com.ntu.planner.exception.ApiException;
import com.ntu.planner.repository.CourseRepository;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;

    public CourseService(CourseRepository courseRepository, CourseMapper courseMapper) {
        this.courseRepository = courseRepository;
        this.courseMapper = courseMapper;
    }

    @Transactional(readOnly = true)
    public List<CourseDto> listCourses(String query, CourseCategory category) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return courseRepository.findAll().stream()
                .filter(course -> category == null || course.getCategory() == category)
                .filter(course -> normalizedQuery.isBlank()
                        || course.getCode().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                        || course.getTitle().toLowerCase(Locale.ROOT).contains(normalizedQuery))
                .sorted(Comparator.comparing(Course::getCode))
                .map(courseMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Course getEntity(String code) {
        return courseRepository.findByCode(code)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Unknown course code: " + code));
    }

    @Transactional(readOnly = true)
    public CourseDto getCourse(String code) {
        return courseMapper.toDto(getEntity(code));
    }

    @Transactional(readOnly = true)
    public Map<String, Course> findByCodes(List<String> courseCodes) {
        Map<String, Course> courses = new LinkedHashMap<>();
        if (courseCodes == null) {
            return courses;
        }
        for (String courseCode : courseCodes) {
            courseRepository.findByCode(courseCode).ifPresent(course -> courses.put(course.getCode(), course));
        }
        return courses;
    }
}
