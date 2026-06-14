package com.ntu.planner.service;

import com.ntu.planner.dto.PreferenceDto;
import com.ntu.planner.entity.Preference;
import com.ntu.planner.entity.StudentProfile;
import com.ntu.planner.exception.ApiException;
import com.ntu.planner.repository.PreferenceRepository;
import com.ntu.planner.repository.StudentProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PreferenceService {
    private final PreferenceRepository preferenceRepository;
    private final StudentProfileRepository studentProfileRepository;

    public PreferenceService(
            PreferenceRepository preferenceRepository,
            StudentProfileRepository studentProfileRepository) {
        this.preferenceRepository = preferenceRepository;
        this.studentProfileRepository = studentProfileRepository;
    }

    @Transactional(readOnly = true)
    public PreferenceDto getPreferences(Long studentId) {
        return preferenceRepository.findByStudent_Id(studentId)
                .map(this::toDto)
                .orElseGet(() -> {
                    StudentProfile student = getStudent(studentId);
                    return new PreferenceDto(student.getId(), "09:00", "17:30", false, student.getMaxCreditsPerSemester());
                });
    }

    @Transactional
    public PreferenceDto updatePreferences(Long studentId, PreferenceDto request) {
        StudentProfile student = getStudent(studentId);
        Preference preference = preferenceRepository.findByStudent_Id(studentId).orElseGet(Preference::new);
        preference.setStudent(student);
        preference.setPreferredStartTime(valueOrDefault(request.preferredStartTime(), "09:00"));
        preference.setPreferredEndTime(valueOrDefault(request.preferredEndTime(), "17:30"));
        preference.setAvoidFriday(request.avoidFriday());
        preference.setMaxCreditsPerSemester(request.maxCreditsPerSemester() > 0
                ? request.maxCreditsPerSemester()
                : student.getMaxCreditsPerSemester());
        return toDto(preferenceRepository.save(preference));
    }

    private StudentProfile getStudent(Long studentId) {
        return studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Unknown student id: " + studentId));
    }

    private PreferenceDto toDto(Preference preference) {
        return new PreferenceDto(
                preference.getStudent().getId(),
                preference.getPreferredStartTime(),
                preference.getPreferredEndTime(),
                preference.isAvoidFriday(),
                preference.getMaxCreditsPerSemester());
    }

    private String valueOrDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
