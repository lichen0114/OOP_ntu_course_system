package com.ntu.planner.dto;

public record PreferenceDto(
        Long studentId,
        String preferredStartTime,
        String preferredEndTime,
        boolean avoidFriday,
        int maxCreditsPerSemester
) {
}
