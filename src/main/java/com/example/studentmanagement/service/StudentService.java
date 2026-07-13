package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface StudentService {
    Page<Student> search(String keyword, Pageable pageable);
    Student findById(Long id);
    Student save(Student student);
    void delete(Long id);
}
