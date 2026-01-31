package com.genc.hospmgmt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class HospitalPatientManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(HospitalPatientManagementApplication.class, args);
	}
	
}
