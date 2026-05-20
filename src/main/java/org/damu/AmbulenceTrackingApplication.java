package org.damu;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AmbulenceTrackingApplication {

	public static void main(String[] args) {
		SpringApplication.run(AmbulenceTrackingApplication.class, args);
	}

}
