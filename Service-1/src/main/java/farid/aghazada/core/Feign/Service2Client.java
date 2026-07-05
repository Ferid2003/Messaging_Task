package farid.aghazada.core.Feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import farid.aghazada.core.Component.WorkloadClientFallback;
import farid.aghazada.core.DTO.Trainer.TrainerSummaryResponseDto;

@FeignClient(name = "SERVICE2", fallback = WorkloadClientFallback.class)
public interface Service2Client {

    @GetMapping("/workload/{trainerUsername}")
    ResponseEntity<TrainerSummaryResponseDto> getWorkloadByTrainerUsername(@PathVariable String trainerUsername);
}
