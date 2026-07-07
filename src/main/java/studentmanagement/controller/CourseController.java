package com.example.studentmanagement.controller;

import com.example.studentmanagement.entity.Course;
import com.example.studentmanagement.entity.Department;
import com.example.studentmanagement.exception.ResourceNotFoundException;
import com.example.studentmanagement.repository.CourseRepository;
import com.example.studentmanagement.repository.DepartmentRepository;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseRepository courseRepository;
    private final DepartmentRepository departmentRepository;

    public CourseController(CourseRepository courseRepository, DepartmentRepository departmentRepository) {
        this.courseRepository = courseRepository;
        this.departmentRepository = departmentRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("courses", courseRepository.findAll(Sort.by("code")));
        return "courses/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        Course course = new Course();
        course.setDepartment(new Department());
        model.addAttribute("course", course);
        formData(model);
        return "courses/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Course course,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (course.getDepartment() == null || course.getDepartment().getId() == null) {
            bindingResult.rejectValue("department", "department.required", "Department is required");
        }
        if (bindingResult.hasErrors()) {
            formData(model);
            return "courses/form";
        }
        courseRepository.save(course);
        redirectAttributes.addFlashAttribute("success", "Course saved successfully.");
        return "redirect:/courses";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("course", find(id));
        formData(model);
        return "courses/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseRepository.delete(find(id));
        redirectAttributes.addFlashAttribute("success", "Course deleted successfully.");
        return "redirect:/courses";
    }

    private void formData(Model model) {
        model.addAttribute("departments", departmentRepository.findAll(Sort.by("name")));
    }

    private Course find(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
    }
}
