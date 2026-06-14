package com.ntu.planner.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ntu.planner.dto.GeneratePlanRequestDto;
import com.ntu.planner.dto.ScheduleDto;
import com.ntu.planner.dto.SemesterPlanDto;
import com.ntu.planner.enums.Term;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SchedulePlannerServiceTest {
    @MockBean
    private AiScheduleService aiScheduleService;

    @Autowired
    private SchedulePlannerService schedulePlannerService;

    @Test
    void generatePlanUsesMockedAiServiceAndHydratesCourses() {
        ScheduleDto aiSchedule = new ScheduleDto(1L, List.of(
                new SemesterPlanDto(1, Term.FALL, List.of("IM1003", "MATH1201"), List.of(), null)));
        when(aiScheduleService.generateSchedule(eq(1L), any(), any(), eq("prefer AI electives")))
                .thenReturn(aiSchedule);

        var response = schedulePlannerService.generatePlan(new GeneratePlanRequestDto(1L, "prefer AI electives"));

        assertThat(response.schedule().semesters()).hasSize(1);
        assertThat(response.schedule().semesters().getFirst().courses())
                .extracting("code")
                .containsExactly("IM1003", "MATH1201");
        assertThat(response.validation()).isNotNull();
        verify(aiScheduleService).generateSchedule(eq(1L), any(), any(), eq("prefer AI electives"));
    }
}
