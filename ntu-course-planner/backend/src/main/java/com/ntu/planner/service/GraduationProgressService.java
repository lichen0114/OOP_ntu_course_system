package com.ntu.planner.service;

import com.ntu.planner.dto.GraduationProgressDto;
import com.ntu.planner.entity.Course;
import com.ntu.planner.entity.StudentProfile;
import com.ntu.planner.enums.CourseCategory;
import com.ntu.planner.enums.GeneralEducationDimension;
import com.ntu.planner.exception.ApiException;
import com.ntu.planner.repository.CourseRepository;
import com.ntu.planner.repository.StudentProfileRepository;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GraduationProgressService {
    private final StudentProfileRepository studentProfileRepository;
    private final CourseRepository courseRepository;

    public GraduationProgressService(
            StudentProfileRepository studentProfileRepository,
            CourseRepository courseRepository) {
        this.studentProfileRepository = studentProfileRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public GraduationProgressDto getProgress(Long studentId) {
        StudentProfile student = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Unknown student id: " + studentId));
        List<Course> courses = courseRepository.findAll();
        Set<String> completed = student.getCompletedCourses();
        Set<String> wishlist = student.getWishlist();

        List<Course> required = courses.stream()
                .filter(course -> course.getCategory() == CourseCategory.REQUIRED)
                .sorted(Comparator.comparing(Course::getCode))
                .toList();
        List<String> missingRequired = required.stream()
                .map(Course::getCode)
                .filter(code -> !completed.contains(code))
                .toList();

        Set<GeneralEducationDimension> completedDimensions = new LinkedHashSet<>();
        int completedCredits = 0;
        int wishlistCredits = 0;
        for (Course course : courses) {
            if (completed.contains(course.getCode())) {
                completedCredits += course.getCredits();
                if (course.getGeneralEducationDimension() != null) {
                    completedDimensions.add(course.getGeneralEducationDimension());
                }
            }
            if (wishlist.contains(course.getCode())) {
                wishlistCredits += course.getCredits();
            }
        }

        List<GeneralEducationDimension> missingDimensions = Arrays.stream(GeneralEducationDimension.values())
                .filter(dimension -> !completedDimensions.contains(dimension))
                .toList();

        return new GraduationProgressDto(
                completedCredits,
                wishlistCredits,
                required.size(),
                required.size() - missingRequired.size(),
                missingRequired,
                completedDimensions,
                missingDimensions);
    }
}
