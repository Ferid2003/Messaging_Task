package farid.aghazada.service2.DTO;

import java.util.List;

public record TrainerSummaryResponseDto(
    String trainerUsername,
    String trainerFirstName,
    String trainerLastName,
    Boolean isActive,
    List<YearSummaryDto> years
) {}
