package com.example.offline_payrollProcessing.schedular;

import java.time.YearMonth;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.example.offline_payrollProcessing.service.PayrollService;

import jakarta.annotation.PostConstruct;

@Component
public class PayrollScheduler {

	private final PayrollService payrollService;

	public PayrollScheduler(PayrollService payrollService) {
		this.payrollService = payrollService;
	}
	
    @Scheduled(cron = "0 34 18 * * *") // Run at 18:34 (6:34 PM) every day
	public void processMonthlyPayroll() {

		String month = YearMonth.now()
		        .getMonth()
		        .name();


		payrollService.processPayroll(month);
	}

}
