package com.example.studentmanagement.controller;

import com.example.studentmanagement.dto.DashboardStats;
import com.example.studentmanagement.entity.AttendanceStatus;
import com.example.studentmanagement.repository.AttendanceRepository;
import com.example.studentmanagement.repository.CourseRepository;
import com.example.studentmanagement.repository.DepartmentRepository;
import com.example.studentmanagement.repository.FeeRepository;
import com.example.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final AttendanceRepository attendanceRepository;
    private final FeeRepository feeRepository;

    public DashboardController(StudentRepository studentRepository,
                               DepartmentRepository departmentRepository,
                               CourseRepository courseRepository,
                               AttendanceRepository attendanceRepository,
                               FeeRepository feeRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
        this.attendanceRepository = attendanceRepository;
        this.feeRepository = feeRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        DashboardStats stats = new DashboardStats(
                studentRepository.count(),
                departmentRepository.count(),
                courseRepository.count(),
                attendanceRepository.countByStatus(AttendanceStatus.PRESENT),
                attendanceRepository.countByStatus(AttendanceStatus.ABSENT),
                feeRepository.totalFees(),
                feeRepository.paidFees(),
                feeRepository.balanceFees()
        );
        model.addAttribute("stats", stats);
        model.addAttribute("recentStudents", studentRepository.findTop5ByOrderByIdDesc());
        return "dashboard/index";
    }
}
