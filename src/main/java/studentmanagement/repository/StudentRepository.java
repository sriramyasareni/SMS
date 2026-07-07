package com.example.studentmanagement.repository;

import com.example.studentmanagement.entity.Student;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    @Override
    @EntityGraph(attributePaths = "department")
    Page<Student> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "department")
    List<Student> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "department")
    java.util.Optional<Student> findById(Long id);

    @EntityGraph(attributePaths = "department")
    Page<Student> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrAdmissionNumberContainingIgnoreCase(
            String firstName, String lastName, String admissionNumber, Pageable pageable);

    @EntityGraph(attributePaths = "department")
    List<Student> findTop5ByOrderByIdDesc();
}
