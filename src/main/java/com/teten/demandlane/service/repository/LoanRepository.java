package com.teten.demandlane.service.repository;

import com.teten.demandlane.service.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    long countByUserIdAndReturnedAtIsNull(Long userId);

    long countByUserIdAndReturnedAtIsNullAndDueDateBefore(
            Long userId, LocalDateTime now
    );

    List<Loan> findByUserId(Long userId);

    List<Loan> findByUserIdAndBookIdAndReturnedAtIsNull(Long userId, Long bookId);
}
