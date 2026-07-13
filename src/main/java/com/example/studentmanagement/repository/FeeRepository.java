package com.example.studentmanagement.repository;

import com.example.studentmanagement.entity.Fee;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FeeRepository extends JpaRepository<Fee, Long> {
    @Override
    @EntityGraph(attributePaths = "student")
    List<Fee> findAll(Sort sort);

    @Override
    @EntityGraph(attributePaths = "student")
    Optional<Fee> findById(Long id);

    @EntityGraph(attributePaths = "student")
    List<Fee> findByStudentIdOrderByPaymentDateDesc(Long studentId);

    @Query("select coalesce(sum(f.totalAmount), 0) from Fee f")
    BigDecimal totalFees();

    @Query("select coalesce(sum(f.paidAmount), 0) from Fee f")
    BigDecimal paidFees();

    @Query("select coalesce(sum(f.balanceAmount), 0) from Fee f")
    BigDecimal balanceFees();
}
