package com.example.studentmanagement.controller;

import com.example.studentmanagement.entity.Attendance;
import com.example.studentmanagement.entity.AttendanceStatus;
import com.example.studentmanagement.entity.Course;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.exception.ResourceNotFoundException;
import com.example.studentmanagement.repository.AttendanceRepository;
import com.example.studentmanagement.repository.CourseRepository;
import com.example.studentmanagement.repository.StudentRepository;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.YearMonth;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public AttendanceController(AttendanceRepository attendanceRepository,
                                StudentRepository studentRepository,
                                CourseRepository courseRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       Model model) {
        LocalDate start = from == null ? YearMonth.now().atDay(1) : from;
        LocalDate end = to == null ? YearMonth.now().atEndOfMonth() : to;
        model.addAttribute("records", attendanceRepository.findByAttendanceDateBetween(start, end));
        model.addAttribute("from", start);
        model.addAttribute("to", end);
        return "attendance/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        Attendance attendance = new Attendance();
        attendance.setAttendanceDate(LocalDate.now());
        attendance.setStudent(new Student());
        attendance.setCourse(new Course());
        model.addAttribute("attendance", attendance);
        formData(model);
        return "attendance/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Attendance attendance,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (attendance.getStudent() == null || attendance.getStudent().getId() == null) {
            bindingResult.rejectValue("student", "student.required", "Student is required");
        }
        if (attendance.getCourse() == null || attendance.getCourse().getId() == null) {
            bindingResult.rejectValue("course", "course.required", "Course is required");
        }
        if (bindingResult.hasErrors()) {
            formData(model);
            return "attendance/form";
        }
        attendanceRepository.save(attendance);
        redirectAttributes.addFlashAttribute("success", "Attendance saved successfully.");
        return "redirect:/attendance";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("attendance", find(id));
        formData(model);
        return "attendance/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        attendanceRepository.delete(find(id));
        redirectAttributes.addFlashAttribute("success", "Attendance deleted successfully.");
        return "redirect:/attendance";
    }

    private void formData(Model model) {
        model.addAttribute("students", studentRepository.findAll(Sort.by("firstName")));
        model.addAttribute("courses", courseRepository.findAll(Sort.by("code")));
        model.addAttribute("statuses", AttendanceStatus.values());
    }

    private Attendance find(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found"));
    }
}
