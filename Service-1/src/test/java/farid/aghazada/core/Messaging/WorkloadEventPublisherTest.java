package farid.aghazada.core.Messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jms.UncategorizedJmsException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.core.MessagePostProcessor;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageType;

import farid.aghazada.core.DTO.Workload.ActionType;
import farid.aghazada.core.DTO.Workload.WorkloadCreationDto;
import jakarta.jms.TextMessage;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.broker.BrokerService;

class WorkloadEventPublisherTest {

    private static final String QUEUE = "workload.queue";

    private BrokerService broker;
    private JmsTemplate jmsTemplate;
    private WorkloadEventPublisher publisher;

    @BeforeEach
    void startEmbeddedBroker() throws Exception {
        broker = new BrokerService();
        broker.setBrokerName("test-broker");
        broker.setPersistent(false);
        broker.addConnector("vm://test-broker");
        broker.start();

        ActiveMQConnectionFactory connectionFactory = new ActiveMQConnectionFactory("vm://test-broker");
        jmsTemplate = new JmsTemplate(connectionFactory);
        jmsTemplate.setReceiveTimeout(2000);
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT);
        jmsTemplate.setMessageConverter(converter);

        publisher = new WorkloadEventPublisher(jmsTemplate);
        java.lang.reflect.Field field = WorkloadEventPublisher.class.getDeclaredField("workloadQueue");
        field.setAccessible(true);
        field.set(publisher, QUEUE);
    }

    @AfterEach
    void stopEmbeddedBroker() throws Exception {
        broker.stop();
    }

    @Test
    void publishSendsWorkloadAsJsonMessage() throws Exception {
        WorkloadCreationDto dto = new WorkloadCreationDto(
                "john.smith", "John", "Smith", true, "2026-07-01", 60L, ActionType.ADD);

        publisher.publish(dto);

        TextMessage received = (TextMessage) jmsTemplate.receive(QUEUE);

        assertThat(received).isNotNull();
        assertThat(received.getText())
                .contains("\"trainerUsername\":\"john.smith\"")
                .contains("\"actionType\":\"ADD\"")
                .contains("\"trainingDuration\":60");
    }

    @Test
    void publishSwallowsBrokerFailureInsteadOfPropagating() throws Exception {
        JmsTemplate failingTemplate = mock(JmsTemplate.class);
        doThrow(new UncategorizedJmsException("broker down"))
                .when(failingTemplate).convertAndSend(anyString(), any(), any(MessagePostProcessor.class));

        WorkloadEventPublisher failingPublisher = new WorkloadEventPublisher(failingTemplate);
        java.lang.reflect.Field field = WorkloadEventPublisher.class.getDeclaredField("workloadQueue");
        field.setAccessible(true);
        field.set(failingPublisher, QUEUE);

        WorkloadCreationDto dto = new WorkloadCreationDto(
                "john.smith", "John", "Smith", true, "2026-07-01", 60L, ActionType.ADD);

        assertThatCode(() -> failingPublisher.publish(dto)).doesNotThrowAnyException();
    }
}
