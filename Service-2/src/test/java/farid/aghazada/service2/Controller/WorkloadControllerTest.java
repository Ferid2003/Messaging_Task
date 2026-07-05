package farid.aghazada.service2.Controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import farid.aghazada.service2.DTO.MonthSummaryDto;
import farid.aghazada.service2.DTO.TrainerSummaryResponseDto;
import farid.aghazada.service2.DTO.YearSummaryDto;
import farid.aghazada.common.Security.JwtService;
import farid.aghazada.service2.Service.WorkloadService;

@WebMvcTest(WorkloadController.class)
@AutoConfigureMockMvc(addFilters = false)
class WorkloadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WorkloadService workloadService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void getWorkload_found_returns200WithBody() throws Exception {
        TrainerSummaryResponseDto response = new TrainerSummaryResponseDto(
                "john.doe", "John", "Doe", true,
                List.of(new YearSummaryDto(2026, 35L,
                        List.of(new MonthSummaryDto("JANUARY", 10L),
                                new MonthSummaryDto("JUNE", 25L))))
        );

        when(workloadService.getWorkloadByTrainerUsername("john.doe")).thenReturn(response);

        mockMvc.perform(get("/workload/john.doe"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trainerUsername").value("john.doe"))
                .andExpect(jsonPath("$.trainerFirstName").value("John"))
                .andExpect(jsonPath("$.trainerLastName").value("Doe"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.years[0].year").value(2026))
                .andExpect(jsonPath("$.years[0].totalHours").value(35))
                .andExpect(jsonPath("$.years[0].months[0].month").value("JANUARY"))
                .andExpect(jsonPath("$.years[0].months[0].totalHours").value(10))
                .andExpect(jsonPath("$.years[0].months[1].month").value("JUNE"))
                .andExpect(jsonPath("$.years[0].months[1].totalHours").value(25));
    }

    @Test
    void getWorkload_notFound_returns400() throws Exception {
        when(workloadService.getWorkloadByTrainerUsername("unknown"))
                .thenThrow(new IllegalArgumentException("Workload not found for trainer username: unknown"));

        mockMvc.perform(get("/workload/unknown"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Workload not found for trainer username: unknown"));
    }
}
