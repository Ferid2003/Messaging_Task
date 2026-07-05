package farid.aghazada.service2.Messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import farid.aghazada.service2.DTO.WorkloadCreationDto;
import farid.aghazada.service2.Service.WorkloadService;

@Component
public class WorkloadQueueListener {

    private static final Logger log = LoggerFactory.getLogger(WorkloadQueueListener.class);

    private final WorkloadService workloadService;

    public WorkloadQueueListener(WorkloadService workloadService) {
        this.workloadService = workloadService;
    }

    @JmsListener(destination = "${app.jms.workload-queue}")
    public void onWorkloadEvent(WorkloadCreationDto workloadCreationDto) {
        log.info("Received workload event for trainer: {}", workloadCreationDto.trainerUsername());
        workloadService.createWorkload(workloadCreationDto);
    }
}
