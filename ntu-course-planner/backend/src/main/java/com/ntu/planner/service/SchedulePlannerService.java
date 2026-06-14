package com.ntu.planner.service;

import com.ntu.planner.dto.CourseDto;
import com.ntu.planner.dto.GeneratePlanRequestDto;
import com.ntu.planner.dto.MoveCourseRequestDto;
import com.ntu.planner.dto.PlanResponseDto;
import com.ntu.planner.dto.ScheduleDto;
import com.ntu.planner.dto.SemesterPlanDto;
import com.ntu.planner.entity.Course;
import com.ntu.planner.enums.CourseCategory;
import com.ntu.planner.enums.Term;
import com.ntu.planner.exception.ApiException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SchedulePlannerService {
    private final AiScheduleService aiScheduleService;
    private final CourseService courseService;
    private final CourseMapper courseMapper;
    private final PreferenceService preferenceService;
    private final ScheduleValidationService scheduleValidationService;

    public SchedulePlannerService(
            AiScheduleService aiScheduleService,
            CourseService courseService,
            CourseMapper courseMapper,
            PreferenceService preferenceService,
            ScheduleValidationService scheduleValidationService) {
        this.aiScheduleService = aiScheduleService;
        this.courseService = courseService;
        this.courseMapper = courseMapper;
        this.preferenceService = preferenceService;
        this.scheduleValidationService = scheduleValidationService;
    }

    @Transactional(readOnly = true)
    public PlanResponseDto generatePlan(GeneratePlanRequestDto request) {
        Long studentId = request.studentId() == null ? 1L : request.studentId();
        List<CourseDto> catalog = courseService.listCourses(null, null).stream()
                .filter(course -> !course.blocked())
                .toList();
        ScheduleDto generated = aiScheduleService.generateSchedule(
                studentId,
                catalog,
                preferenceService.getPreferences(studentId),
                request.note());
        ScheduleDto hydrated = hydrate(new ScheduleDto(studentId, generated.semesters()));
        return new PlanResponseDto(hydrated, scheduleValidationService.validate(hydrated));
    }

    @Transactional(readOnly = true)
    public PlanResponseDto validatePlan(ScheduleDto schedule) {
        ScheduleDto hydrated = hydrate(schedule);
        return new PlanResponseDto(hydrated, scheduleValidationService.validate(hydrated));
    }

    @Transactional(readOnly = true)
    public PlanResponseDto moveCourse(MoveCourseRequestDto request) {
        if (request.schedule() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "schedule is required.");
        }
        if (request.courseCode() == null || request.courseCode().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "courseCode is required.");
        }
        if (request.sourceSemester() == null || request.targetSemester() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "sourceSemester and targetSemester are required.");
        }

        List<SemesterPlanDto> updated = new ArrayList<>();
        boolean targetFound = false;
        for (SemesterPlanDto semester : request.schedule().semesters()) {
            List<String> codes = new ArrayList<>(courseCodes(semester));
            if (sameSemester(semester.year(), semester.term(), request.sourceSemester().year(), request.sourceSemester().term())) {
                codes.removeIf(code -> code.equals(request.courseCode()));
            }
            if (sameSemester(semester.year(), semester.term(), request.targetSemester().year(), request.targetSemester().term())) {
                targetFound = true;
                if (!codes.contains(request.courseCode())) {
                    codes.add(request.courseCode());
                }
            }
            updated.add(new SemesterPlanDto(semester.year(), semester.term(), codes, List.of(), null));
        }
        if (!targetFound) {
            updated.add(new SemesterPlanDto(
                    request.targetSemester().year(),
                    request.targetSemester().term(),
                    List.of(request.courseCode()),
                    List.of(),
                    null));
        }

        Long studentId = request.studentId() == null ? request.schedule().studentId() : request.studentId();
        ScheduleDto moved = new ScheduleDto(studentId == null ? 1L : studentId, updated);
        ScheduleDto hydrated = hydrate(moved);
        return new PlanResponseDto(hydrated, scheduleValidationService.validate(hydrated));
    }

    public ScheduleDto emptyEightSemesterSchedule(Long studentId) {
        List<SemesterPlanDto> semesters = new ArrayList<>();
        for (int year = 1; year <= 4; year++) {
            semesters.add(new SemesterPlanDto(year, Term.FALL, List.of(), List.of(), 0));
            semesters.add(new SemesterPlanDto(year, Term.SPRING, List.of(), List.of(), 0));
        }
        return new ScheduleDto(studentId, semesters);
    }

    private ScheduleDto hydrate(ScheduleDto schedule) {
        Long studentId = schedule.studentId() == null ? 1L : schedule.studentId();
        List<SemesterPlanDto> input = schedule.semesters() == null
                ? emptyEightSemesterSchedule(studentId).semesters()
                : schedule.semesters();
        List<String> allCodes = input.stream().flatMap(semester -> courseCodes(semester).stream()).distinct().toList();
        Map<String, Course> courseByCode = courseService.findByCodes(allCodes);

        List<SemesterPlanDto> semesters = input.stream()
                .map(semester -> hydrateSemester(semester, courseByCode))
                .sorted(Comparator.comparing(SemesterPlanDto::year)
                        .thenComparing(semester -> semester.term() == Term.FALL ? 0 : 1))
                .toList();
        return new ScheduleDto(studentId, semesters);
    }

    private SemesterPlanDto hydrateSemester(SemesterPlanDto semester, Map<String, Course> courseByCode) {
        List<String> codes = new ArrayList<>(courseCodes(semester));
        List<CourseDto> courses = codes.stream()
                .map(courseByCode::get)
                .filter(course -> course != null)
                .map(courseMapper::toDto)
                .toList();
        int credits = courses.stream().mapToInt(CourseDto::credits).sum();
        return new SemesterPlanDto(semester.year(), semester.term(), codes, courses, credits);
    }

    private List<String> courseCodes(SemesterPlanDto semester) {
        if (semester.courseCodes() != null && !semester.courseCodes().isEmpty()) {
            return semester.courseCodes();
        }
        if (semester.courses() == null) {
            return List.of();
        }
        return semester.courses().stream().map(CourseDto::code).toList();
    }

    private boolean sameSemester(Integer leftYear, Term leftTerm, Integer rightYear, Term rightTerm) {
        return leftYear != null && leftYear.equals(rightYear) && leftTerm == rightTerm;
    }
}
