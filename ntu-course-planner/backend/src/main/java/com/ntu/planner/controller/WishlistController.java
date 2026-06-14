package com.ntu.planner.controller;

import com.ntu.planner.dto.CourseDto;
import com.ntu.planner.service.WishlistService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students/{studentId}/wishlist")
public class WishlistController {
    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public List<CourseDto> getWishlist(@PathVariable Long studentId) {
        return wishlistService.getWishlist(studentId);
    }

    @PostMapping("/{courseCode}")
    public List<CourseDto> addCourse(@PathVariable Long studentId, @PathVariable String courseCode) {
        return wishlistService.addCourse(studentId, courseCode);
    }

    @DeleteMapping("/{courseCode}")
    public List<CourseDto> removeCourse(@PathVariable Long studentId, @PathVariable String courseCode) {
        return wishlistService.removeCourse(studentId, courseCode);
    }
}
