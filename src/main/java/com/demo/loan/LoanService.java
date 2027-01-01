package com.demo.loan;

import java.io.Serializable;
import java.math.*;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {
    public record Summary(long pending, long approved, BigDecimal approvedAmount) implements Serializable {}
    public record LoanEvent(Long loanId, String status) {}

    private static final double ANNUAL_RATE = 0.30; // demo assumption
    @org.springframework.beans.factory.annotation.Value("${app.events.enabled:true}") private boolean eventsEnabled;
    private final LoanRepository repo;
    private final KafkaTemplate<String, Object> kafka;
    private final PaymentRepository payments;

    public LoanService(LoanRepository repo, KafkaTemplate<String, Object> kafka, PaymentRepository payments) {
        this.payments = payments;
        this.repo = repo;
        this.kafka = kafka;
    }

    static BigDecimal monthlyPayment(BigDecimal amount, int months) {
        double r = ANNUAL_RATE / 12;
        double payment = amount.doubleValue() * r / (1 - Math.pow(1 + r, -months));
        return BigDecimal.valueOf(payment).setScale(2, RoundingMode.HALF_UP);
    }

    public List<Loan> list(String email, boolean officer) {
        return officer ? repo.findAll(Sort.by(Sort.Direction.DESC, "id")) : repo.findByOwnerOrderByIdDesc(email);
    }

    public List<Payment> payments(String email) { return payments.findByOwnerOrderByIdDesc(email); }

    @Transactional
    public Payment pay(Long id, String email) {
        Loan loan = repo.findById(id).filter(l -> email.equals(l.getOwner()))
                .orElseThrow(() -> new NoSuchElementException("Loan not found"));
        return payments.save(new Payment(id, email, loan.payInstalment()));
    }

    @Cacheable("summary")
    public Summary summary() {
        return new Summary(repo.countByStatus(Loan.Status.PENDING),
                repo.countByStatus(Loan.Status.APPROVED), repo.approvedTotal());
    }

    @CacheEvict(value = "summary", allEntries = true)
    public Loan apply(String email, String name, BigDecimal amount, int months) {
        Loan loan = new Loan(name, amount, months, monthlyPayment(amount, months));
        loan.assignTo(email);
        return publish(repo.save(loan));
    }

    @CacheEvict(value = "summary", allEntries = true)
    public Loan decide(Long id, Loan.Status decision) {
        Loan loan = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Loan not found"));
        loan.decide(decision);
        return publish(repo.save(loan));
    }

    // Production would use a transactional outbox so no event is lost.
    private Loan publish(Loan loan) {
        if (eventsEnabled) kafka.send("loan-events", loan.getId().toString(), new LoanEvent(loan.getId(), loan.getStatus().name()));
        return loan;
    }
}
