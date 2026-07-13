package com.example.studentmanagement.repository;

import com.example.studentmanagement.entity.Marks;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarksRepository extends JpaRepository<Marks, Long> {
    @Override
    @EntityGraph(attributePaths = {"student", "course"})
    List<Marks> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = {"student", "course"})
    Optional<Marks> findById(Long id);

    @EntityGraph(attributePaths = {"student", "course"})
    List<Marks> findByStudentId(Long studentId);
}
