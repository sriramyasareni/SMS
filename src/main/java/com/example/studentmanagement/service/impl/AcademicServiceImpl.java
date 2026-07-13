package com.example.studentmanagement.service.impl;

import com.example.studentmanagement.entity.AttendanceStatus;
import com.example.studentmanagement.entity.Fee;
import com.example.studentmanagement.entity.Marks;
import com.example.studentmanagement.exception.BusinessException;
import com.example.studentmanagement.repository.AttendanceRepository;
import com.example.studentmanagement.service.AcademicService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class AcademicServiceImpl implements AcademicService {

    private final AttendanceRepository attendanceRepository;

    public AcademicServiceImpl(AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    @Override
    public Marks calculateGrade(Marks marks) {
        if (marks.getMarksObtained() != null
                && marks.getMaxMarks() != null
                && marks.getMarksObtained().compareTo(marks.getMaxMarks()) > 0) {
            throw new BusinessException("Marks obtained cannot be greater than max marks.");
        }
        BigDecimal percentage = marks.getPercentage();
        String grade;
        if (percentage.compareTo(BigDecimal.valueOf(90)) >= 0) grade = "A+";
        else if (percentage.compareTo(BigDecimal.valueOf(80)) >= 0) grade = "A";
        else if (percentage.compareTo(BigDecimal.valueOf(70)) >= 0) grade = "B";
        else if (percentage.compareTo(BigDecimal.valueOf(60)) >= 0) grade = "C";
        else if (percentage.compareTo(BigDecimal.valueOf(50)) >= 0) grade = "D";
        else grade = "F";
        marks.setGrade(grade);
        return marks;
    }

    @Override
    public Fee calculateBalance(Fee fee) {
        if (fee.getPaidAmount() != null
                && fee.getTotalAmount() != null
                && fee.getPaidAmount().compareTo(fee.getTotalAmount()) > 0) {
            throw new BusinessException("Paid amount cannot be greater than total amount.");
        }
        fee.calculateBalance();
        return fee;
    }

    @Override
    public BigDecimal attendancePercentage(Long studentId) {
        long total = attendanceRepository.countByStudentId(studentId);
        if (total == 0) {
            return BigDecimal.ZERO;
        }
        long present = attendanceRepository.countByStudentIdAndStatus(studentId, AttendanceStatus.PRESENT);
        return BigDecimal.valueOf(present)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
    }
}
