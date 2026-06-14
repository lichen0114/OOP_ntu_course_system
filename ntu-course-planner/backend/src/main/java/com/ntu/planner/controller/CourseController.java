package com.ntu.planner.controller;

import com.ntu.planner.dto.CourseDto;
import com.ntu.planner.enums.CourseCategory;
import com.ntu.planner.service.CourseService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseDto> listCourses(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) CourseCategory category) {
        return courseService.listCourses(query, category);
    }

    @GetMapping("/{code}")
    public CourseDto getCourse(@PathVariable String code) {
        return courseService.getCourse(code);
    }
}
