package farid.aghazada.service2.Service;

import java.time.Month;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import farid.aghazada.service2.DTO.ActionType;
import farid.aghazada.service2.DTO.MonthSummaryDto;
import farid.aghazada.service2.DTO.TrainerSummaryResponseDto;
import farid.aghazada.service2.DTO.WorkloadCreationDto;
import farid.aghazada.service2.DTO.YearSummaryDto;
import farid.aghazada.service2.Entity.WorkloadEntity;
import farid.aghazada.service2.Repository.WorkloadRepository;

@Service
public class WorkloadService {

    private final WorkloadRepository workloadRepository;

    public WorkloadService(WorkloadRepository workloadRepository) {
        this.workloadRepository = workloadRepository;
    }

    public TrainerSummaryResponseDto getWorkloadByTrainerUsername(String trainerUsername) {
        WorkloadEntity entity = workloadRepository.findById(trainerUsername)
                .orElseThrow(() -> new IllegalArgumentException("Workload not found for trainer username: " + trainerUsername));

        List<YearSummaryDto> years = entity.getTrainerWorkload().entrySet().stream()
                .map(yearEntry -> {
                    List<MonthSummaryDto> months = yearEntry.getValue().entrySet().stream()
                            .map(monthEntry -> new MonthSummaryDto(
                                        Month.of(monthEntry.getKey()).name(),
                                        monthEntry.getValue()
                            ))
                            .toList();

                    Long yearTotal = yearEntry.getValue().values().stream()
                        .mapToLong(Long::longValue).sum();


                    return new YearSummaryDto(yearEntry.getKey(), yearTotal, months);
                })
        .toList();

        return new TrainerSummaryResponseDto(
                entity.getTrainerUsername(),
                entity.getTrainerFirstName(),
                entity.getTrainerLastName(),
                entity.getIsActive(),
                years
        );
    }

    public void createWorkload(WorkloadCreationDto workloadCreationDto) {

        int year = Integer.parseInt(workloadCreationDto.trainingDate().substring(0, 4));
        int month = Integer.parseInt(workloadCreationDto.trainingDate().substring(5, 7));

        Optional<WorkloadEntity> existingWorkload = workloadRepository.findById(workloadCreationDto.trainerUsername());

        if (existingWorkload.isPresent()) {

            WorkloadEntity workloadEntity = existingWorkload.get();
            workloadEntity.setTrainerFirstName(workloadCreationDto.trainerFirstName());
            workloadEntity.setTrainerLastName(workloadCreationDto.trainerLastName());
            workloadEntity.setIsActive(workloadCreationDto.isActive());

            Map<Integer, Map<Integer, Long>> trainerWorkload = workloadEntity.getTrainerWorkload();

            Map<Integer, Long> monthWorkload = trainerWorkload.getOrDefault(year, new HashMap<>());

            Long currentDuration = monthWorkload.getOrDefault(month, 0L);

            if (workloadCreationDto.actionType() == ActionType.ADD) {
                monthWorkload.put(month, currentDuration + workloadCreationDto.trainingDuration());
            } else if (workloadCreationDto.actionType() == ActionType.DELETE) {
                if (currentDuration < workloadCreationDto.trainingDuration()) {
                    throw new IllegalArgumentException("Cannot delete more training duration than currently exists.");
                }
                monthWorkload.put(month, currentDuration - workloadCreationDto.trainingDuration());
            }

            trainerWorkload.put(year, monthWorkload);
            workloadEntity.setTrainerWorkload(trainerWorkload);
            workloadRepository.save(workloadEntity);
            
        }else {
            if(workloadCreationDto.actionType() == ActionType.DELETE) {
                throw new IllegalArgumentException("Cannot delete a workload that does not exist.");
            }

            WorkloadEntity entity = new WorkloadEntity();
            entity.setTrainerUsername(workloadCreationDto.trainerUsername());
            entity.setTrainerFirstName(workloadCreationDto.trainerFirstName());
            entity.setTrainerLastName(workloadCreationDto.trainerLastName());
            entity.setIsActive(workloadCreationDto.isActive());

            Map<Integer, Map<Integer, Long>> trainerWorkload = new HashMap<>();
            Map<Integer, Long> monthWorkload = new HashMap<>();
            monthWorkload.put(month, workloadCreationDto.trainingDuration());
            trainerWorkload.put(year, monthWorkload);
            entity.setTrainerWorkload(trainerWorkload);

            workloadRepository.save(entity);
        }
    }

}
