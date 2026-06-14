package com.ntu.planner.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

@Entity
public class Preference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false, unique = true)
    private StudentProfile student;

    @Column(nullable = false)
    private String preferredStartTime;

    @Column(nullable = false)
    private String preferredEndTime;

    @Column(nullable = false)
    private boolean avoidFriday;

    @Column(nullable = false)
    private int maxCreditsPerSemester;

    public Long getId() {
        return id;
    }

    public StudentProfile getStudent() {
        return student;
    }

    public void setStudent(StudentProfile student) {
        this.student = student;
    }

    public String getPreferredStartTime() {
        return preferredStartTime;
    }

    public void setPreferredStartTime(String preferredStartTime) {
        this.preferredStartTime = preferredStartTime;
    }

    public String getPreferredEndTime() {
        return preferredEndTime;
    }

    public void setPreferredEndTime(String preferredEndTime) {
        this.preferredEndTime = preferredEndTime;
    }

    public boolean isAvoidFriday() {
        return avoidFriday;
    }

    public void setAvoidFriday(boolean avoidFriday) {
        this.avoidFriday = avoidFriday;
    }

    public int getMaxCreditsPerSemester() {
        return maxCreditsPerSemester;
    }

    public void setMaxCreditsPerSemester(int maxCreditsPerSemester) {
        this.maxCreditsPerSemester = maxCreditsPerSemester;
    }
}
