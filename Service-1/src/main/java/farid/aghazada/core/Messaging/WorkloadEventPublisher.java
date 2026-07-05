package farid.aghazada.core.Messaging;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

import farid.aghazada.core.DTO.Workload.WorkloadCreationDto;

@Component
public class WorkloadEventPublisher {

    private final JmsTemplate jmsTemplate;

    @Value("${app.jms.workload-queue}")
    private String workloadQueue;

    public WorkloadEventPublisher(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public void publish(WorkloadCreationDto workloadCreationDto) {
        jmsTemplate.convertAndSend(workloadQueue, workloadCreationDto);
    }
}
