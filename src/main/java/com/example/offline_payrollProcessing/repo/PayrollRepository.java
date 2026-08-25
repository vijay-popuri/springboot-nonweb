package com.example.offline_payrollProcessing.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.offline_payrollProcessing.Entity.Payroll;

public interface PayrollRepository extends JpaRepository<Payroll, Long> {

    List<Payroll> findByMonth(String month);

}
