package farid.aghazada.service2.Messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.messaging.handler.annotation.Header;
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
    public void onWorkloadEvent(WorkloadCreationDto workloadCreationDto,
                                 @Header(value = "traceId", required = false) String traceId) {
        MDC.put("traceId", traceId != null ? traceId : "NO-TRACE");
        try {
            String validationError = validate(workloadCreationDto);
            if (validationError != null) {
                // Permanently bad message - retrying won't fix it, so log loudly and let the
                // (transacted) session commit here instead of burning redelivery attempts.
                log.error("Discarding invalid workload event ({}): {}", validationError, workloadCreationDto);
                return;
            }

            log.info("Received workload event for trainer: {}", workloadCreationDto.trainerUsername());
            workloadService.createWorkload(workloadCreationDto);
        } catch (RuntimeException e) {
            // Transient failure (e.g. DB hiccup) - rethrow so the container rolls back and
            // ActiveMQ's redelivery policy retries, eventually routing to the DLQ if it never succeeds.
            log.error("Failed to process workload event for trainer {}: {}",
                    workloadCreationDto.trainerUsername(), e.getMessage(), e);
            throw e;
        } finally {
            MDC.remove("traceId");
        }
    }

    private String validate(WorkloadCreationDto dto) {
        if (dto.trainerUsername() == null || dto.trainerUsername().isBlank()) {
            return "trainerUsername is missing";
        }
        if (dto.trainingDate() == null || dto.trainingDate().isBlank()) {
            return "trainingDate is missing";
        }
        if (dto.trainingDuration() == null || dto.trainingDuration() <= 0) {
            return "trainingDuration must be a positive number";
        }
        if (dto.actionType() == null) {
            return "actionType is missing";
        }
        return null;
    }
}
