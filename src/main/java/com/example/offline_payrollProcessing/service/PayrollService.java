package com.example.offline_payrollProcessing.service;

import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.example.offline_payrollProcessing.Entity.Attendance;
import com.example.offline_payrollProcessing.Entity.Employee;
import com.example.offline_payrollProcessing.Entity.Payroll;
import com.example.offline_payrollProcessing.repo.AttendanceRepository;
import com.example.offline_payrollProcessing.repo.EmployeeRepository;
import com.example.offline_payrollProcessing.repo.PayrollRepository;

@Service
public class PayrollService {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final PayrollRepository payrollRepository;

    public PayrollService(
            EmployeeRepository employeeRepository,
            AttendanceRepository attendanceRepository,
            PayrollRepository payrollRepository) {

        this.employeeRepository = employeeRepository;
        this.attendanceRepository = attendanceRepository;
        this.payrollRepository = payrollRepository;
    }

    public void processPayroll(String month) {

        // 1. Get active employees
        List<Employee> employees =
                employeeRepository.findByStatus("ACTIVE");

        for (Employee employee : employees) {

            // 2. Get attendance
            Optional<Attendance> attendanceOpt =
                    attendanceRepository
                            .findByEmployee_IdAndMonth(
                                    employee.getId(),
                                    month);
            System.out.println("the attendance is " + attendanceOpt+":"+month);

            // 3. Validate attendance exists
            if (attendanceOpt.isEmpty()) {
                continue;
            }

            Attendance attendance = attendanceOpt.get();

            // 4. Validate attendance data
            validateAttendance(attendance);

            // 5. Calculate salary
            BigDecimal basicSalary =
                    employee.getBasicSalary();

            BigDecimal overtimeAmount =
                    calculateOvertime(attendance);

            BigDecimal grossSalary =
                    basicSalary.add(overtimeAmount);

            // 6. Calculate deductions
            BigDecimal tax =
                    calculateTax(grossSalary);

            BigDecimal otherDeductions =
                    calculateOtherDeductions(employee);

            // 7. Calculate net salary
            BigDecimal netSalary =
                    grossSalary
                            .subtract(tax)
                            .subtract(otherDeductions);

            // 8. Create Payroll
            Payroll payroll = Payroll.builder()
                    .employee(employee)
                    .month(month)
                    .basicSalary(basicSalary)
                    .overtimeAmount(overtimeAmount)
                    .grossSalary(grossSalary)
                    .tax(tax)
                    .otherDeductions(otherDeductions)
                    .netSalary(netSalary)
                    .processedAt(LocalDateTime.now())
                    .build();

            // 9. Save payroll
            payrollRepository.save(payroll);

            System.out.println(
                    "Payroll processed for: "
                            + employee.getEmployeeCode());
        }

        // 10. Generate report
        generatePayrollReport(month);
    }

    private void validateAttendance(Attendance attendance) {

        if (attendance.getWorkingDays() <= 0) {
            throw new IllegalArgumentException(
                    "Working days must be greater than zero");
        }

        if (attendance.getPresentDays() < 0) {
            throw new IllegalArgumentException(
                    "Present days cannot be negative");
        }

        if (attendance.getPresentDays()
                > attendance.getWorkingDays()) {

            throw new IllegalArgumentException(
                    "Present days cannot exceed working days");
        }

        if (attendance.getOvertimeHours() < 0) {
            throw new IllegalArgumentException(
                    "Overtime hours cannot be negative");
        }
    }

    private BigDecimal calculateOvertime(
            Attendance attendance) {

        BigDecimal overtimeRate =
                BigDecimal.valueOf(200);

        return overtimeRate.multiply(
                BigDecimal.valueOf(
                        attendance.getOvertimeHours()));
    }

    private BigDecimal calculateTax(
            BigDecimal grossSalary) {

        return grossSalary
                .multiply(BigDecimal.valueOf(0.10))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateOtherDeductions(
            Employee employee) {

        return BigDecimal.valueOf(1000);
    }

    private void generatePayrollReport(String month) {

        List<Payroll> payrolls = payrollRepository.findAll();
        System.out.println("the payroll data is " + payrolls);

//        String fileName = "payroll_" + month + ".xlsx";
        String fileName =
                "/app/reports/payroll_" + month + ".xlsx";

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Payroll Report");

            // Header
            Row header = sheet.createRow(0);

            header.createCell(0).setCellValue("Employee ID");
            header.createCell(1).setCellValue("Employee Code");
            header.createCell(2).setCellValue("Employee Name");
            header.createCell(3).setCellValue("Month");
            header.createCell(4).setCellValue("Basic Salary");
            header.createCell(5).setCellValue("Overtime Amount");
            header.createCell(6).setCellValue("Gross Salary");
            header.createCell(7).setCellValue("Tax");
            header.createCell(8).setCellValue("Other Deductions");
            header.createCell(9).setCellValue("Net Salary");
            header.createCell(10).setCellValue("Processed At");

            int rowNumber = 1;

            for (Payroll payroll : payrolls) {

                if (payroll.getMonth().equals(month)) {

                    Row row = sheet.createRow(rowNumber++);

                    Employee employee = payroll.getEmployee();

                    row.createCell(0)
                            .setCellValue(employee.getId());

                    row.createCell(1)
                            .setCellValue(employee.getEmployeeCode());

                    row.createCell(2)
                            .setCellValue(employee.getName());

                    row.createCell(3)
                            .setCellValue(payroll.getMonth());

                    row.createCell(4)
                            .setCellValue(
                                    payroll.getBasicSalary().doubleValue());

                    row.createCell(5)
                            .setCellValue(
                                    payroll.getOvertimeAmount().doubleValue());

                    row.createCell(6)
                            .setCellValue(
                                    payroll.getGrossSalary().doubleValue());

                    row.createCell(7)
                            .setCellValue(
                                    payroll.getTax().doubleValue());

                    row.createCell(8)
                            .setCellValue(
                                    payroll.getOtherDeductions().doubleValue());

                    row.createCell(9)
                            .setCellValue(
                                    payroll.getNetSalary().doubleValue());

                    row.createCell(10)
                            .setCellValue(
                                    payroll.getProcessedAt().toString());
                }
            }

            // Auto-size columns
            for (int i = 0; i <= 10; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream outputStream =
                         new FileOutputStream(fileName)) {

                workbook.write(outputStream);
            }

            System.out.println(
                    "Excel report generated: " + fileName);

        } catch (IOException e) {

            throw new RuntimeException(
                    "Failed to generate payroll Excel report", e);
        }
    }
}