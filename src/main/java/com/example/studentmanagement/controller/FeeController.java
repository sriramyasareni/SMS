package com.example.studentmanagement.controller;

import com.example.studentmanagement.entity.Fee;
import com.example.studentmanagement.entity.PaymentMode;
import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.exception.ResourceNotFoundException;
import com.example.studentmanagement.repository.FeeRepository;
import com.example.studentmanagement.repository.StudentRepository;
import com.example.studentmanagement.service.AcademicService;
import jakarta.validation.Valid;
import java.time.LocalDate;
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
@RequestMapping("/fees")
public class FeeController {

    private final FeeRepository feeRepository;
    private final StudentRepository studentRepository;
    private final AcademicService academicService;

    public FeeController(FeeRepository feeRepository,
                         StudentRepository studentRepository,
                         AcademicService academicService) {
        this.feeRepository = feeRepository;
        this.studentRepository = studentRepository;
        this.academicService = academicService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("fees", feeRepository.findAll(Sort.by(Sort.Direction.DESC, "paymentDate")));
        return "fees/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        Fee fee = new Fee();
        fee.setPaymentDate(LocalDate.now());
        fee.setStudent(new Student());
        model.addAttribute("fee", fee);
        formData(model);
        return "fees/form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute Fee fee,
                       BindingResult bindingResult,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        if (fee.getStudent() == null || fee.getStudent().getId() == null) {
            bindingResult.rejectValue("student", "student.required", "Student is required");
        }
        if (fee.getPaidAmount() != null
                && fee.getTotalAmount() != null
                && fee.getPaidAmount().compareTo(fee.getTotalAmount()) > 0) {
            bindingResult.rejectValue("paidAmount", "fee.range", "Paid amount cannot exceed total amount");
        }
        if (bindingResult.hasErrors()) {
            formData(model);
            return "fees/form";
        }
        feeRepository.save(academicService.calculateBalance(fee));
        redirectAttributes.addFlashAttribute("success", "Fee payment saved successfully.");
        return "redirect:/fees";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("fee", find(id));
        formData(model);
        return "fees/form";
    }

    @GetMapping("/history")
    public String history(@RequestParam(required = false) Long studentId, Model model) {
        model.addAttribute("students", studentRepository.findAll(Sort.by("firstName")));
        if (studentId != null) {
            model.addAttribute("selectedStudentId", studentId);
            model.addAttribute("payments", feeRepository.findByStudentIdOrderByPaymentDateDesc(studentId));
        }
        return "fees/history";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        feeRepository.delete(find(id));
        redirectAttributes.addFlashAttribute("success", "Fee payment deleted successfully.");
        return "redirect:/fees";
    }

    private void formData(Model model) {
        model.addAttribute("students", studentRepository.findAll(Sort.by("firstName")));
        model.addAttribute("paymentModes", PaymentMode.values());
    }

    private Fee find(Long id) {
        return feeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fee record not found"));
    }
}
