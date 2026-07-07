package com.example.studentmanagement.controller;

import com.example.studentmanagement.repository.AttendanceRepository;
import com.example.studentmanagement.repository.FeeRepository;
import com.example.studentmanagement.repository.MarksRepository;
import com.example.studentmanagement.repository.StudentRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final MarksRepository marksRepository;
    private final FeeRepository feeRepository;

    public ReportController(StudentRepository studentRepository,
                            AttendanceRepository attendanceRepository,
                            MarksRepository marksRepository,
                            FeeRepository feeRepository) {
        this.studentRepository = studentRepository;
        this.attendanceRepository = attendanceRepository;
        this.marksRepository = marksRepository;
        this.feeRepository = feeRepository;
    }

    @GetMapping("/students")
    public String students(Model model) {
        model.addAttribute("students", studentRepository.findAll(Sort.by("admissionNumber")));
        return "reports/students";
    }

    @GetMapping("/attendance")
    public String attendance(Model model) {
        LocalDate start = YearMonth.now().atDay(1);
        LocalDate end = YearMonth.now().atEndOfMonth();
        model.addAttribute("records", attendanceRepository.findByAttendanceDateBetween(start, end));
        return "reports/attendance";
    }

    @GetMapping("/marks")
    public String marks(Model model) {
        model.addAttribute("marks", marksRepository.findAll(Sort.by("examName")));
        return "reports/marks";
    }

    @GetMapping("/fees")
    public String fees(Model model) {
        model.addAttribute("fees", feeRepository.findAll(Sort.by(Sort.Direction.DESC, "paymentDate")));
        return "reports/fees";
    }
}
