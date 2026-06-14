package com.ntu.planner.service;

import com.ntu.planner.dto.ScheduleDto;
import com.ntu.planner.dto.SemesterPlanDto;
import com.ntu.planner.dto.ValidationResultDto;
import com.ntu.planner.entity.Course;
import com.ntu.planner.entity.Preference;
import com.ntu.planner.entity.StudentProfile;
import com.ntu.planner.entity.TimeSlot;
import com.ntu.planner.enums.CourseCategory;
import com.ntu.planner.enums.GeneralEducationDimension;
import com.ntu.planner.enums.SemesterOffered;
import com.ntu.planner.enums.Term;
import com.ntu.planner.exception.ApiException;
import com.ntu.planner.repository.CourseRepository;
import com.ntu.planner.repository.PreferenceRepository;
import com.ntu.planner.repository.StudentProfileRepository;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleValidationService {
    private final CourseRepository courseRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final PreferenceRepository preferenceRepository;

    public ScheduleValidationService(
            CourseRepository courseRepository,
            StudentProfileRepository studentProfileRepository,
            PreferenceRepository preferenceRepository) {
        this.courseRepository = courseRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.preferenceRepository = preferenceRepository;
    }

    @Transactional(readOnly = true)
    public ValidationResultDto validate(ScheduleDto schedule) {
        Long studentId = schedule.studentId() == null ? 1L : schedule.studentId();
        StudentProfile student = studentProfileRepository.findById(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Unknown student id: " + studentId));
        Preference preference = preferenceRepository.findByStudent_Id(studentId).orElse(null);
        int maxCredits = preference == null
                ? student.getMaxCreditsPerSemester()
                : Math.min(student.getMaxCreditsPerSemester(), preference.getMaxCreditsPerSemester());

        Map<String, Course> courseByCode = new LinkedHashMap<>();
        courseRepository.findAll().forEach(course -> courseByCode.put(course.getCode(), course));

        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<String> completedOrPrior = new LinkedHashSet<>(student.getCompletedCourses());
        Set<String> plannedOrCompleted = new LinkedHashSet<>(student.getCompletedCourses());
        int totalCredits = 0;

        List<SemesterPlanDto> semesters = schedule.semesters() == null ? List.of() : schedule.semesters().stream()
                .sorted(Comparator.comparing(SemesterPlanDto::year)
                        .thenComparing(semester -> semester.term() == Term.FALL ? 0 : 1))
                .toList();

        for (SemesterPlanDto semester : semesters) {
            List<String> courseCodes = normalizedCourseCodes(semester);
            List<Course> semesterCourses = new ArrayList<>();
            int semesterCredits = 0;

            if (isExchangeSemester(student, semester) && !courseCodes.isEmpty()) {
                errors.add("Year " + semester.year() + " " + semester.term()
                        + " is marked as exchange; local NTU courses are not allowed.");
            }

            for (String courseCode : courseCodes) {
                Course course = courseByCode.get(courseCode);
                if (course == null) {
                    errors.add("Unknown course code in schedule: " + courseCode);
                    continue;
                }
                semesterCourses.add(course);
                semesterCredits += course.getCredits();
                totalCredits += course.getCredits();
                plannedOrCompleted.add(course.getCode());

                if (course.isBlocked()) {
                    errors.add(course.getCode() + " is blocked"
                            + (course.getBlockingReason() == null ? "." : ": " + course.getBlockingReason()));
                }
                if (!isOffered(course.getSemesterOffered(), semester.term())) {
                    errors.add(course.getCode() + " is offered in " + course.getSemesterOffered()
                            + " but scheduled in " + semester.term() + ".");
                }
                for (String prerequisiteCode : course.getPrerequisiteCodes()) {
                    if (!completedOrPrior.contains(prerequisiteCode)) {
                        errors.add(course.getCode() + " requires prerequisite " + prerequisiteCode
                                + " before Year " + semester.year() + " " + semester.term() + ".");
                    }
                }
            }

            if (semesterCredits > maxCredits) {
                errors.add("Year " + semester.year() + " " + semester.term() + " has " + semesterCredits
                        + " credits, above the limit of " + maxCredits + ".");
            } else if (semesterCredits > 0 && semesterCredits < student.getMinCreditsPerSemester()) {
                warnings.add("Year " + semester.year() + " " + semester.term() + " has only " + semesterCredits
                        + " credits; normal load is at least " + student.getMinCreditsPerSemester() + ".");
            }

            errors.addAll(findTimeConflicts(semester, semesterCourses));
            semesterCourses.forEach(course -> completedOrPrior.add(course.getCode()));
        }

        List<String> missingRequiredCourses = courseByCode.values().stream()
                .filter(course -> course.getCategory() == CourseCategory.REQUIRED)
                .map(Course::getCode)
                .filter(code -> !plannedOrCompleted.contains(code))
                .sorted()
                .toList();
        if (!missingRequiredCourses.isEmpty()) {
            warnings.add("Missing required courses: " + String.join(", ", missingRequiredCourses) + ".");
        }

        Set<GeneralEducationDimension> completedDimensions = new LinkedHashSet<>();
        for (String courseCode : plannedOrCompleted) {
            Course course = courseByCode.get(courseCode);
            if (course != null && course.getGeneralEducationDimension() != null) {
                completedDimensions.add(course.getGeneralEducationDimension());
            }
        }
        List<GeneralEducationDimension> missingDimensions = Arrays.stream(GeneralEducationDimension.values())
                .filter(dimension -> !completedDimensions.contains(dimension))
                .toList();
        if (!missingDimensions.isEmpty()) {
            warnings.add("Missing general education dimensions: " + missingDimensions + ".");
        }

        return new ValidationResultDto(
                errors.isEmpty(),
                errors,
                warnings,
                totalCredits,
                missingRequiredCourses,
                missingDimensions);
    }

    private List<String> normalizedCourseCodes(SemesterPlanDto semester) {
        if (semester.courseCodes() != null && !semester.courseCodes().isEmpty()) {
            return semester.courseCodes();
        }
        if (semester.courses() == null) {
            return List.of();
        }
        return semester.courses().stream().map(course -> course.code()).toList();
    }

    private boolean isExchangeSemester(StudentProfile student, SemesterPlanDto semester) {
        return student.getExchangeYear() != null
                && student.getExchangeYear().equals(semester.year())
                && student.getExchangeTerm() == semester.term();
    }

    private boolean isOffered(SemesterOffered offered, Term term) {
        return offered == SemesterOffered.BOTH
                || (offered == SemesterOffered.FALL && term == Term.FALL)
                || (offered == SemesterOffered.SPRING && term == Term.SPRING);
    }

    private List<String> findTimeConflicts(SemesterPlanDto semester, List<Course> courses) {
        List<ScheduledSlot> slots = new ArrayList<>();
        for (Course course : courses) {
            for (TimeSlot slot : course.getTimeSlots()) {
                slots.add(new ScheduledSlot(
                        course.getCode(),
                        slot.getDayOfWeek(),
                        LocalTime.parse(slot.getStartTime()),
                        LocalTime.parse(slot.getEndTime())));
            }
        }

        List<String> conflicts = new ArrayList<>();
        for (int i = 0; i < slots.size(); i++) {
            for (int j = i + 1; j < slots.size(); j++) {
                ScheduledSlot first = slots.get(i);
                ScheduledSlot second = slots.get(j);
                if (first.dayOfWeek().equals(second.dayOfWeek())
                        && first.start().isBefore(second.end())
                        && second.start().isBefore(first.end())) {
                    conflicts.add("Time conflict in Year " + semester.year() + " " + semester.term()
                            + ": " + first.courseCode() + " overlaps " + second.courseCode()
                            + " on " + first.dayOfWeek() + ".");
                }
            }
        }
        return conflicts;
    }

    private record ScheduledSlot(String courseCode, String dayOfWeek, LocalTime start, LocalTime end) {
    }
}
