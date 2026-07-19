package farid.aghazada.core.Messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.JmsException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import farid.aghazada.core.DTO.Workload.WorkloadCreationDto;

@Component
public class WorkloadEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(WorkloadEventPublisher.class);

    private final JmsTemplate jmsTemplate;

    @Value("${app.jms.workload-queue}")
    private String workloadQueue;

    public WorkloadEventPublisher(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void publish(WorkloadCreationDto workloadCreationDto) {
        String traceId = MDC.get("traceId");
        try {
            jmsTemplate.convertAndSend(workloadQueue, workloadCreationDto, message -> {
                if (traceId != null) {
                    message.setStringProperty("traceId", traceId);
                }
                return message;
            });
        } catch (JmsException e) {
            // The Training write already committed by the time this runs (see TrainingService),
            // so a broker outage here must not fail the HTTP response for a succeeded operation.
            log.error("Failed to publish workload event for trainer {} (action {}): {}",
                    workloadCreationDto.trainerUsername(), workloadCreationDto.actionType(), e.getMessage(), e);
        }
    }
}
