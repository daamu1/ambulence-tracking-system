package org.damu;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"app.realtime.redis-pubsub.enabled=false",
		"app.realtime.rabbit-consumer.enabled=false"
})
class AmbulenceTrackingApplicationTests {

	@Test
	void contextLoads() {
	}

}
