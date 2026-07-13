package com.example.studentmanagement.repository;

import com.example.studentmanagement.entity.Course;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
    @Override
    @EntityGraph(attributePaths = "department")
    List<Course> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "department")
    Optional<Course> findById(Long id);

    @EntityGraph(attributePaths = "department")
    List<Course> findByDepartmentId(Long departmentId);
}
