package farid.aghazada.service2.DTO;

public record WorkloadCreationDto(
    String trainerUsername,
    String trainerFirstName,
    String trainerLastName,
    Boolean isActive,
    String trainingDate,
    Long trainingDuration,
    ActionType actionType
) {}
