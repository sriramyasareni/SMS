package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Fee;
import com.example.studentmanagement.entity.Marks;
import java.math.BigDecimal;

public interface AcademicService {
    Marks calculateGrade(Marks marks);
    Fee calculateBalance(Fee fee);
    BigDecimal attendancePercentage(Long studentId);
}
