package com.example.offline_payrollProcessing.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.offline_payrollProcessing.Entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByStatus(String status);


}