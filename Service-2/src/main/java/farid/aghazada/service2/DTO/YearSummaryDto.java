package farid.aghazada.service2.DTO;

import java.util.List;

public record YearSummaryDto(
    int year,
    Long totalHours,
    List<MonthSummaryDto> months
) {}
