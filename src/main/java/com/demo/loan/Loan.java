package com.demo.loan;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Loan {
    public enum Status { PENDING, APPROVED, REJECTED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Version private long version; // stops two officers deciding the same loan
    private String customerName;
    private BigDecimal amount;
    private int months;
    private BigDecimal monthlyPayment;
    @Enumerated(EnumType.STRING) private Status status = Status.PENDING;
    private Instant createdAt = Instant.now();

    protected Loan() {}

    public Loan(String customerName, BigDecimal amount, int months, BigDecimal monthlyPayment) {
        this.customerName = customerName;
        this.amount = amount;
        this.months = months;
        this.monthlyPayment = monthlyPayment;
    }

    public void decide(Status decision) {
        if (status != Status.PENDING || decision == Status.PENDING)
            throw new IllegalStateException("Only a pending loan can be approved or rejected");
        status = decision;
    }

    public Long getId() { return id; }
    public String getCustomerName() { return customerName; }
    public BigDecimal getAmount() { return amount; }
    public int getMonths() { return months; }
    public BigDecimal getMonthlyPayment() { return monthlyPayment; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
