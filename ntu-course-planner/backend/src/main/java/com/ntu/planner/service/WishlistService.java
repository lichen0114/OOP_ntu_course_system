package com.ntu.planner.service;

import com.ntu.planner.dto.CourseDto;
import com.ntu.planner.entity.StudentProfile;
import com.ntu.planner.exception.ApiException;
import com.ntu.planner.repository.StudentProfileRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WishlistService {
    private final StudentProfileRepository studentProfileRepository;
    private final CourseService courseService;

    public WishlistService(StudentProfileRepository studentProfileRepository, CourseService courseService) {
        this.studentProfileRepository = studentProfileRepository;
        this.courseService = courseService;
    }

    @Transactional(readOnly = true)
    public List<CourseDto> getWishlist(Long studentId) {
        StudentProfile student = getStudent(studentId);
        return student.getWishlist().stream()
                .map(courseService::getCourse)
                .sorted(Comparator.comparing(CourseDto::code))
                .toList();
    }

    @Transactional
    public List<CourseDto> addCourse(Long studentId, String courseCode) {
        StudentProfile student = getStudent(studentId);
        courseService.getEntity(courseCode);
        student.getWishlist().add(courseCode);
        studentProfileRepository.save(student);
        return getWishlist(studentId);
    }

    @Transactional
    public List<CourseDto> removeCourse(Long studentId, String courseCode) {
        StudentProfile student = getStudent(studentId);
        student.getWishlist().remove(courseCode);
        studentProfileRepository.save(student);
        return getWishlist(studentId);
    }

    private StudentProfile getStudent(Long studentId) {
        return studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Unknown student id: " + studentId));
    }
}
