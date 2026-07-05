package farid.aghazada.core.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import farid.aghazada.core.DTO.Trainer.TrainerSummaryResponseDto;
import farid.aghazada.core.Feign.Service2Client;

@Component
public class WorkloadClientFallback implements Service2Client{

    private static final Logger log = LoggerFactory.getLogger(WorkloadClientFallback.class);

    @Override
    public ResponseEntity<TrainerSummaryResponseDto> getWorkloadByTrainerUsername(String trainerUsername) {
        log.error("Workload service is unavailable. Could not get workload for trainer: {}",
                trainerUsername);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

}
