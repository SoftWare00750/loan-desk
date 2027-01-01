package com.demo.loan;

import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    java.util.List<Loan> findByOwnerOrderByIdDesc(String owner);

    long countByStatus(Loan.Status status);

    @Query("select coalesce(sum(l.amount), 0) from Loan l where l.status = com.demo.loan.Loan.Status.APPROVED")
    BigDecimal approvedTotal();
}
