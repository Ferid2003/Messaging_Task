package farid.aghazada.core.DTO.Workload;

public record WorkloadCreationDto(
    String trainerUsername,
    String trainerFirstName,
    String trainerLastName,
    Boolean isActive,
    String trainingDate,
    Long trainingDuration,
    ActionType actionType
) {}
