package com.example.studentmanagement.dto;

import java.math.BigDecimal;

public record DashboardStats(
        long totalStudents,
        long totalDepartments,
        long totalCourses,
        long presentCount,
        long absentCount,
        BigDecimal totalFees,
        BigDecimal paidFees,
        BigDecimal balanceFees
) {
}
