package farid.aghazada.service2;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
		"spring.activemq.broker-url=vm://localhost?broker.persistent=false"
})
class Service2ApplicationTests {

	@Test
	void contextLoads() {
	}

}
