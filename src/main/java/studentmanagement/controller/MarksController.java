package com.example.studentmanagement.controller;

import com.example.studentmanagement.entity.Course;
import com.example.studentmanagement.entity.Marks;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.exception.ResourceNotFoundException;
import com.example.studentmanagement.repository.CourseRepository;
import com.example.studentmanagement.repository.MarksRepository;
import com.example.studentmanagement.repository.StudentRepository;
import com.example.studentmanagement.service.AcademicService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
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
@RequestMapping("/marks")
public class MarksController {

    private final MarksRepository marksRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final AcademicService academicService;

    public MarksController(MarksRepository marksRepository,
                           StudentRepository studentRepository,
                           CourseRepository courseRepository,
                           AcademicService academicService) {
        this.marksRepository = marksRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.academicService = academicService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("marks", marksRepository.findAll(Sort.by("examName")));
        return "marks/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        Marks marks = new Marks();
        marks.setStudent(new Student());
        marks.setCourse(new Course());
        model.addAttribute("marksRecord", marks);
        formData(model);
        return "marks/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("marksRecord") Marks marks,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (marks.getStudent() == null || marks.getStudent().getId() == null) {
            bindingResult.rejectValue("student", "student.required", "Student is required");
        }
        if (marks.getCourse() == null || marks.getCourse().getId() == null) {
            bindingResult.rejectValue("course", "course.required", "Course is required");
        }
        if (marks.getMarksObtained() != null
                && marks.getMaxMarks() != null
                && marks.getMarksObtained().compareTo(marks.getMaxMarks()) > 0) {
            bindingResult.rejectValue("marksObtained", "marks.range", "Marks obtained cannot exceed max marks");
        }
        if (bindingResult.hasErrors()) {
            formData(model);
            return "marks/form";
        }
        marksRepository.save(academicService.calculateGrade(marks));
        redirectAttributes.addFlashAttribute("success", "Marks saved successfully.");
        return "redirect:/marks";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("marksRecord", find(id));
        formData(model);
        return "marks/form";
    }

    @GetMapping("/result")
    public String result(@RequestParam(required = false) Long studentId, Model model) {
        model.addAttribute("students", studentRepository.findAll(Sort.by("firstName")));
        if (studentId != null) {
            model.addAttribute("selectedStudentId", studentId);
            model.addAttribute("results", marksRepository.findByStudentId(studentId));
        }
        return "marks/result";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        marksRepository.delete(find(id));
        redirectAttributes.addFlashAttribute("success", "Marks deleted successfully.");
        return "redirect:/marks";
    }

    private void formData(Model model) {
        model.addAttribute("students", studentRepository.findAll(Sort.by("firstName")));
        model.addAttribute("courses", courseRepository.findAll(Sort.by("code")));
    }

    private Marks find(Long id) {
        return marksRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Marks record not found"));
    }
}
