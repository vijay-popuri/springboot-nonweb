package com.example.offline_payrollProcessing.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.offline_payrollProcessing.Entity.Attendance;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByEmployee_IdAndMonth(
            Long employeeId,
            String month);
}