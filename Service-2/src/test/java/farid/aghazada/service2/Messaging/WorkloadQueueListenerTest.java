package farid.aghazada.service2.Messaging;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import farid.aghazada.service2.DTO.ActionType;
import farid.aghazada.service2.DTO.WorkloadCreationDto;
import farid.aghazada.service2.Service.WorkloadService;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.activemq.broker-url=vm://localhost?broker.persistent=false"
})
class WorkloadQueueListenerTest {

    @Autowired
    private JmsTemplate jmsTemplate;

    @MockitoBean
    private WorkloadService workloadService;

    @Test
    void publishedWorkloadEventReachesWorkloadService() {
        WorkloadCreationDto dto = new WorkloadCreationDto(
                "john.smith", "John", "Smith", true, "2026-07-01", 60L, ActionType.ADD);

        jmsTemplate.convertAndSend("workload.queue", dto);

        verify(workloadService, timeout(5000)).createWorkload(any());
    }

    @Test
    void invalidWorkloadEventIsDiscardedWithoutReachingWorkloadService() {
        WorkloadCreationDto invalidDto = new WorkloadCreationDto(
                "john.smith", "John", "Smith", true, "2026-07-01", null, ActionType.ADD);

        jmsTemplate.convertAndSend("workload.queue", invalidDto);

        verify(workloadService, after(2000).never()).createWorkload(any());
    }
}
