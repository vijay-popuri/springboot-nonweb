package com.example.offline_payrollProcessing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OfflinePayrollProcessingApplication {

	public static void main(String[] args) {
		SpringApplication.run(OfflinePayrollProcessingApplication.class, args);
	}

}
