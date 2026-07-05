package farid.aghazada.service2.Service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import farid.aghazada.service2.DTO.ActionType;
import farid.aghazada.service2.DTO.TrainerSummaryResponseDto;
import farid.aghazada.service2.DTO.WorkloadCreationDto;
import farid.aghazada.service2.Entity.WorkloadEntity;
import farid.aghazada.service2.Repository.WorkloadRepository;

@ExtendWith(MockitoExtension.class)
class WorkloadServiceTest {

    @Mock
    private WorkloadRepository workloadRepository;

    @InjectMocks
    private WorkloadService workloadService;

    private WorkloadCreationDto buildDto(String username, String date, Long duration, ActionType actionType) {
        return new WorkloadCreationDto(username, "John", "Doe", true, date, duration, actionType);
    }

    private WorkloadEntity buildEntity(String username, Map<Integer, Map<Integer, Long>> workload) {
        WorkloadEntity entity = new WorkloadEntity();
        entity.setTrainerUsername(username);
        entity.setTrainerFirstName("John");
        entity.setTrainerLastName("Doe");
        entity.setIsActive(true);
        entity.setTrainerWorkload(workload);
        return entity;
    }

    // --- createWorkload tests ---

    @Test
    void createWorkload_newTrainer_ADD_savesEntity() {
        WorkloadCreationDto dto = buildDto("john.doe", "2026-06-15", 10L, ActionType.ADD);
        when(workloadRepository.findById("john.doe")).thenReturn(Optional.empty());

        workloadService.createWorkload(dto);

        ArgumentCaptor<WorkloadEntity> captor = ArgumentCaptor.forClass(WorkloadEntity.class);
        verify(workloadRepository).save(captor.capture());

        WorkloadEntity saved = captor.getValue();
        assertEquals("john.doe", saved.getTrainerUsername());
        assertEquals("John", saved.getTrainerFirstName());
        assertEquals("Doe", saved.getTrainerLastName());
        assertTrue(saved.getIsActive());
        assertEquals(10L, saved.getTrainerWorkload().get(2026).get(6));
    }

    @Test
    void createWorkload_existingTrainer_ADD_addsDuration() {
        Map<Integer, Map<Integer, Long>> workload = new HashMap<>();
        Map<Integer, Long> months = new HashMap<>();
        months.put(6, 10L);
        workload.put(2026, months);

        WorkloadEntity existing = buildEntity("john.doe", workload);
        when(workloadRepository.findById("john.doe")).thenReturn(Optional.of(existing));

        WorkloadCreationDto dto = buildDto("john.doe", "2026-06-20", 5L, ActionType.ADD);
        workloadService.createWorkload(dto);

        ArgumentCaptor<WorkloadEntity> captor = ArgumentCaptor.forClass(WorkloadEntity.class);
        verify(workloadRepository).save(captor.capture());
        assertEquals(15L, captor.getValue().getTrainerWorkload().get(2026).get(6));
    }

    @Test
    void createWorkload_existingTrainer_ADD_newMonth() {
        Map<Integer, Map<Integer, Long>> workload = new HashMap<>();
        Map<Integer, Long> months = new HashMap<>();
        months.put(6, 10L);
        workload.put(2026, months);

        WorkloadEntity existing = buildEntity("john.doe", workload);
        when(workloadRepository.findById("john.doe")).thenReturn(Optional.of(existing));

        WorkloadCreationDto dto = buildDto("john.doe", "2026-01-15", 8L, ActionType.ADD);
        workloadService.createWorkload(dto);

        ArgumentCaptor<WorkloadEntity> captor = ArgumentCaptor.forClass(WorkloadEntity.class);
        verify(workloadRepository).save(captor.capture());

        Map<Integer, Map<Integer, Long>> saved = captor.getValue().getTrainerWorkload();
        assertEquals(10L, saved.get(2026).get(6));
        assertEquals(8L, saved.get(2026).get(1));
    }

    @Test
    void createWorkload_existingTrainer_ADD_newYear() {
        Map<Integer, Map<Integer, Long>> workload = new HashMap<>();
        Map<Integer, Long> months = new HashMap<>();
        months.put(6, 10L);
        workload.put(2026, months);

        WorkloadEntity existing = buildEntity("john.doe", workload);
        when(workloadRepository.findById("john.doe")).thenReturn(Optional.of(existing));

        WorkloadCreationDto dto = buildDto("john.doe", "2027-03-10", 12L, ActionType.ADD);
        workloadService.createWorkload(dto);

        ArgumentCaptor<WorkloadEntity> captor = ArgumentCaptor.forClass(WorkloadEntity.class);
        verify(workloadRepository).save(captor.capture());

        Map<Integer, Map<Integer, Long>> saved = captor.getValue().getTrainerWorkload();
        assertEquals(10L, saved.get(2026).get(6));
        assertEquals(12L, saved.get(2027).get(3));
    }

    @Test
    void createWorkload_existingTrainer_DELETE_subtractsDuration() {
        Map<Integer, Map<Integer, Long>> workload = new HashMap<>();
        Map<Integer, Long> months = new HashMap<>();
        months.put(6, 10L);
        workload.put(2026, months);

        WorkloadEntity existing = buildEntity("john.doe", workload);
        when(workloadRepository.findById("john.doe")).thenReturn(Optional.of(existing));

        WorkloadCreationDto dto = buildDto("john.doe", "2026-06-15", 5L, ActionType.DELETE);
        workloadService.createWorkload(dto);

        ArgumentCaptor<WorkloadEntity> captor = ArgumentCaptor.forClass(WorkloadEntity.class);
        verify(workloadRepository).save(captor.capture());
        assertEquals(5L, captor.getValue().getTrainerWorkload().get(2026).get(6));
    }

    @Test
    void createWorkload_DELETE_moreThanExists_throwsException() {
        Map<Integer, Map<Integer, Long>> workload = new HashMap<>();
        Map<Integer, Long> months = new HashMap<>();
        months.put(6, 5L);
        workload.put(2026, months);

        WorkloadEntity existing = buildEntity("john.doe", workload);
        when(workloadRepository.findById("john.doe")).thenReturn(Optional.of(existing));

        WorkloadCreationDto dto = buildDto("john.doe", "2026-06-15", 10L, ActionType.DELETE);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> workloadService.createWorkload(dto));
        assertEquals("Cannot delete more training duration than currently exists.", ex.getMessage());
        verify(workloadRepository, never()).save(any());
    }

    @Test
    void createWorkload_newTrainer_DELETE_throwsException() {
        when(workloadRepository.findById("john.doe")).thenReturn(Optional.empty());

        WorkloadCreationDto dto = buildDto("john.doe", "2026-06-15", 5L, ActionType.DELETE);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> workloadService.createWorkload(dto));
        assertEquals("Cannot delete a workload that does not exist.", ex.getMessage());
        verify(workloadRepository, never()).save(any());
    }

    @Test
    void createWorkload_updatesTrainerInfo() {
        Map<Integer, Map<Integer, Long>> workload = new HashMap<>();
        Map<Integer, Long> months = new HashMap<>();
        months.put(6, 10L);
        workload.put(2026, months);

        WorkloadEntity existing = buildEntity("john.doe", workload);
        when(workloadRepository.findById("john.doe")).thenReturn(Optional.of(existing));

        WorkloadCreationDto dto = new WorkloadCreationDto(
                "john.doe", "Jane", "Smith", false, "2026-06-15", 5L, ActionType.ADD);
        workloadService.createWorkload(dto);

        ArgumentCaptor<WorkloadEntity> captor = ArgumentCaptor.forClass(WorkloadEntity.class);
        verify(workloadRepository).save(captor.capture());

        WorkloadEntity saved = captor.getValue();
        assertEquals("Jane", saved.getTrainerFirstName());
        assertEquals("Smith", saved.getTrainerLastName());
        assertFalse(saved.getIsActive());
    }

    // --- getWorkloadByTrainerUsername tests ---

    @Test
    void getWorkload_found_returnsCorrectDto() {
        Map<Integer, Map<Integer, Long>> workload = new HashMap<>();
        Map<Integer, Long> months2026 = new HashMap<>();
        months2026.put(1, 10L);
        months2026.put(6, 25L);
        workload.put(2026, months2026);

        Map<Integer, Long> months2027 = new HashMap<>();
        months2027.put(3, 15L);
        workload.put(2027, months2027);

        WorkloadEntity entity = buildEntity("john.doe", workload);
        when(workloadRepository.findById("john.doe")).thenReturn(Optional.of(entity));

        TrainerSummaryResponseDto result = workloadService.getWorkloadByTrainerUsername("john.doe");

        assertEquals("john.doe", result.trainerUsername());
        assertEquals("John", result.trainerFirstName());
        assertEquals("Doe", result.trainerLastName());
        assertTrue(result.isActive());
        assertEquals(2, result.years().size());

        // Find 2026 year summary
        var year2026 = result.years().stream().filter(y -> y.year() == 2026).findFirst().orElseThrow();
        assertEquals(35L, year2026.totalHours());
        assertEquals(2, year2026.months().size());

        var jan = year2026.months().stream().filter(m -> m.month().equals("JANUARY")).findFirst().orElseThrow();
        assertEquals(10L, jan.totalHours());

        var jun = year2026.months().stream().filter(m -> m.month().equals("JUNE")).findFirst().orElseThrow();
        assertEquals(25L, jun.totalHours());

        // Find 2027 year summary
        var year2027 = result.years().stream().filter(y -> y.year() == 2027).findFirst().orElseThrow();
        assertEquals(15L, year2027.totalHours());
        assertEquals(1, year2027.months().size());

        var mar = year2027.months().stream().filter(m -> m.month().equals("MARCH")).findFirst().orElseThrow();
        assertEquals(15L, mar.totalHours());
    }

    @Test
    void getWorkload_notFound_throwsException() {
        when(workloadRepository.findById("unknown")).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> workloadService.getWorkloadByTrainerUsername("unknown"));
        assertEquals("Workload not found for trainer username: unknown", ex.getMessage());
    }
}
