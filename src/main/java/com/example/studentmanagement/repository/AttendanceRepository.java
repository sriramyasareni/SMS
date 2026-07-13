package com.example.studentmanagement.repository;

import com.example.studentmanagement.entity.Attendance;
import com.example.studentmanagement.entity.AttendanceStatus;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    long countByStatus(AttendanceStatus status);

    @EntityGraph(attributePaths = {"student", "course"})
    List<Attendance> findByAttendanceDateBetween(LocalDate start, LocalDate end);

    @Override
    @EntityGraph(attributePaths = {"student", "course"})
    Optional<Attendance> findById(Long id);

    long countByStudentId(Long studentId);

    long countByStudentIdAndStatus(Long studentId, AttendanceStatus status);
}
