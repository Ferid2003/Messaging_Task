package farid.aghazada.core.Congif;

import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.support.converter.MappingJackson2MessageConverter;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.jms.support.converter.MessageType;

import farid.aghazada.core.DTO.Workload.WorkloadCreationDto;

@Configuration
public class JmsConfig {

    @Bean
    public MessageConverter jacksonJmsMessageConverter() {
        MappingJackson2MessageConverter converter = new MappingJackson2MessageConverter();
        converter.setTargetType(MessageType.TEXT);
        // logical type name shared with Service-2's converter, since each service
        // owns its own copy of WorkloadCreationDto rather than a shared DTO jar
        converter.setTypeIdPropertyName("_type");
        converter.setTypeIdMappings(Map.of("workloadCreationDto", WorkloadCreationDto.class));
        return converter;
    }
}
