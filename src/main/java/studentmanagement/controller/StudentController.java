package com.example.studentmanagement.controller;

import com.example.studentmanagement.entity.Department;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.repository.DepartmentRepository;
import com.example.studentmanagement.service.AcademicService;
import com.example.studentmanagement.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;
    private final DepartmentRepository departmentRepository;
    private final AcademicService academicService;

    public StudentController(StudentService studentService,
                             DepartmentRepository departmentRepository,
                             AcademicService academicService) {
        this.studentService = studentService;
        this.departmentRepository = departmentRepository;
        this.academicService = academicService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "id") String sort,
                       @RequestParam(defaultValue = "asc") String dir,
                       Model model) {
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Page<Student> students = studentService.search(keyword, PageRequest.of(page, size, Sort.by(direction, sort)));
        model.addAttribute("students", students);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "students/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        Student student = new Student();
        student.setDepartment(new Department());
        model.addAttribute("student", student);
        formData(model);
        return "students/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Student student,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (student.getDepartment() == null || student.getDepartment().getId() == null) {
            bindingResult.rejectValue("department", "department.required", "Department is required");
        }
        if (bindingResult.hasErrors()) {
            formData(model);
            return "students/form";
        }
        studentService.save(student);
        redirectAttributes.addFlashAttribute("success", "Student saved successfully.");
        return "redirect:/students";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.findById(id));
        model.addAttribute("attendancePercentage", academicService.attendancePercentage(id));
        return "students/view";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.findById(id));
        formData(model);
        return "students/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        studentService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Student deleted successfully.");
        return "redirect:/students";
    }

    private void formData(Model model) {
        model.addAttribute("departments", departmentRepository.findAll(Sort.by("name")));
    }
}
