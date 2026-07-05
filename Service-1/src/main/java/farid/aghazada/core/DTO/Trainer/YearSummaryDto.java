package farid.aghazada.core.DTO.Trainer;

import java.util.List;

public record YearSummaryDto(
    int year,
    Long totalHours,
    List<MonthSummaryDto> months
) {}
