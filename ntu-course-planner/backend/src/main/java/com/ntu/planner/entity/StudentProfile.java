package com.ntu.planner.entity;

import com.ntu.planner.enums.Term;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
public class StudentProfile {
    @Id
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private int entryYear;

    private Integer exchangeYear;

    @Enumerated(EnumType.STRING)
    private Term exchangeTerm;

    @Column(nullable = false)
    private int minCreditsPerSemester;

    @Column(nullable = false)
    private int maxCreditsPerSemester;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "student_completed_courses", joinColumns = @JoinColumn(name = "student_id"))
    @Column(name = "course_code")
    private Set<String> completedCourses = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "student_wishlist", joinColumns = @JoinColumn(name = "student_id"))
    @Column(name = "course_code")
    private Set<String> wishlist = new LinkedHashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public int getEntryYear() {
        return entryYear;
    }

    public void setEntryYear(int entryYear) {
        this.entryYear = entryYear;
    }

    public Integer getExchangeYear() {
        return exchangeYear;
    }

    public void setExchangeYear(Integer exchangeYear) {
        this.exchangeYear = exchangeYear;
    }

    public Term getExchangeTerm() {
        return exchangeTerm;
    }

    public void setExchangeTerm(Term exchangeTerm) {
        this.exchangeTerm = exchangeTerm;
    }

    public int getMinCreditsPerSemester() {
        return minCreditsPerSemester;
    }

    public void setMinCreditsPerSemester(int minCreditsPerSemester) {
        this.minCreditsPerSemester = minCreditsPerSemester;
    }

    public int getMaxCreditsPerSemester() {
        return maxCreditsPerSemester;
    }

    public void setMaxCreditsPerSemester(int maxCreditsPerSemester) {
        this.maxCreditsPerSemester = maxCreditsPerSemester;
    }

    public Set<String> getCompletedCourses() {
        return completedCourses;
    }

    public void setCompletedCourses(Set<String> completedCourses) {
        this.completedCourses = completedCourses;
    }

    public Set<String> getWishlist() {
        return wishlist;
    }

    public void setWishlist(Set<String> wishlist) {
        this.wishlist = wishlist;
    }
}
