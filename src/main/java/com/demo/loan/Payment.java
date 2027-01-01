package com.demo.loan;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private Long loanId;
    private String owner;
    private BigDecimal amount;
    private Instant paidAt = Instant.now();

    protected Payment() {}

    public Payment(Long loanId, String owner, BigDecimal amount) {
        this.loanId = loanId;
        this.owner = owner;
        this.amount = amount;
    }

    public Long getId() { return id; }
    public Long getLoanId() { return loanId; }
    public BigDecimal getAmount() { return amount; }
    public Instant getPaidAt() { return paidAt; }
}
