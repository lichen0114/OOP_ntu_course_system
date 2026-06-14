package com.ntu.planner.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.ntu.planner.dto.ScheduleDto;
import com.ntu.planner.dto.SemesterPlanDto;
import com.ntu.planner.dto.ValidationResultDto;
import com.ntu.planner.enums.GeneralEducationDimension;
import com.ntu.planner.enums.Term;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class ScheduleValidationServiceTest {
    @Autowired
    private ScheduleValidationService validationService;

    @Test
    void detectsTimeConflict() {
        ScheduleDto schedule = schedule(
                semester(1, Term.FALL, "IM1009", "GE-A7-MAT"));

        ValidationResultDto result = validationService.validate(schedule);

        assertThat(result.valid()).isFalse();
        assertThat(result.errors()).anyMatch(error -> error.contains("Time conflict"));
    }

    @Test
    void detectsMissingPrerequisite() {
        ScheduleDto schedule = schedule(
                semester(1, Term.FALL, "CSIE2136"));

        ValidationResultDto result = validationService.validate(schedule);

        assertThat(result.valid()).isFalse();
        assertThat(result.errors()).anyMatch(error -> error.contains("CSIE2136 requires prerequisite CSIE1212"));
    }

    @Test
    void detectsCreditOverload() {
        ScheduleDto schedule = schedule(
                semester(1, Term.FALL,
                        "IM3008", "IM3010", "IM2009", "IM3003", "CSIE1210",
                        "GE-A1-LIT", "GE-A5-SOC", "GE-A7-MAT", "CHIN8012", "FL1001", "PE1001"));

        ValidationResultDto result = validationService.validate(schedule);

        assertThat(result.valid()).isFalse();
        assertThat(result.errors()).anyMatch(error -> error.contains("above the limit"));
    }

    @Test
    void reportsMissingGeneralEducationDimension() {
        ScheduleDto schedule = schedule(
                semester(1, Term.FALL, "IM3008"));

        ValidationResultDto result = validationService.validate(schedule);

        assertThat(result.missingGeneralEducationDimensions())
                .contains(GeneralEducationDimension.NATURAL_SCIENCE, GeneralEducationDimension.QUANTITATIVE_REASONING);
        assertThat(result.warnings()).anyMatch(error -> error.contains("Missing general education dimensions"));
    }

    @Test
    void detectsExchangeSemesterViolation() {
        ScheduleDto schedule = schedule(
                semester(3, Term.SPRING, "IM3007"));

        ValidationResultDto result = validationService.validate(schedule);

        assertThat(result.valid()).isFalse();
        assertThat(result.errors()).anyMatch(error -> error.contains("marked as exchange"));
    }

    @Test
    void acceptsValidEightSemesterSchedule() {
        ScheduleDto schedule = schedule(
                semester(1, Term.FALL, "IM2009", "IM3008", "IM3010", "IM3003", "GE-A7-MAT"),
                semester(1, Term.SPRING, "IM3007", "IM3004", "IM3011", "GE-A6-INF", "GE-A8-LIF"),
                semester(2, Term.FALL, "CSIE1210", "CSIE3510", "GE-A2-HIS", "GE-A3-CIV", "PE2001"),
                semester(2, Term.SPRING, "IM3009", "CSIE1212", "CSIE1211", "CSIE2122", "CHIN8013", "FL1002", "PE2002"),
                semester(3, Term.FALL, "IM4001", "CSIE2136", "CSIE4240", "IM5068", "GE-A4-PHI"),
                semester(3, Term.SPRING),
                semester(4, Term.FALL),
                semester(4, Term.SPRING));

        ValidationResultDto result = validationService.validate(schedule);

        assertThat(result.valid()).isTrue();
        assertThat(result.errors()).isEmpty();
        assertThat(result.missingRequiredCourses()).isEmpty();
        assertThat(result.missingGeneralEducationDimensions()).isEmpty();
    }

    private ScheduleDto schedule(SemesterPlanDto... semesters) {
        return new ScheduleDto(1L, List.of(semesters));
    }

    private SemesterPlanDto semester(int year, Term term, String... courseCodes) {
        return new SemesterPlanDto(year, term, List.of(courseCodes), List.of(), null);
    }
}
