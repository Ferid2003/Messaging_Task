package farid.aghazada.core.Component;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import farid.aghazada.core.DTO.Trainer.TrainerSummaryResponseDto;

class WorkloadClientFallbackTest {

    private final WorkloadClientFallback fallback = new WorkloadClientFallback();

    @Test
    void getWorkloadByTrainerUsernameReturns503ServiceUnavailable() {
        ResponseEntity<TrainerSummaryResponseDto> result = fallback.getWorkloadByTrainerUsername("John.Smith");

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(result.getBody()).isNull();
    }
}
