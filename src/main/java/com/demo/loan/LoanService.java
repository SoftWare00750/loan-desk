package com.demo.loan;

import java.io.Serializable;
import java.math.*;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.cache.annotation.*;
import org.springframework.data.domain.Sort;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class LoanService {
    public record Summary(long pending, long approved, BigDecimal approvedAmount) implements Serializable {}
    public record LoanEvent(Long loanId, String status) {}

    private static final double ANNUAL_RATE = 0.30; // demo assumption
    @org.springframework.beans.factory.annotation.Value("${app.events.enabled:true}") private boolean eventsEnabled;
    private final LoanRepository repo;
    private final KafkaTemplate<String, Object> kafka;

    public LoanService(LoanRepository repo, KafkaTemplate<String, Object> kafka) {
        this.repo = repo;
        this.kafka = kafka;
    }

    static BigDecimal monthlyPayment(BigDecimal amount, int months) {
        double r = ANNUAL_RATE / 12;
        double payment = amount.doubleValue() * r / (1 - Math.pow(1 + r, -months));
        return BigDecimal.valueOf(payment).setScale(2, RoundingMode.HALF_UP);
    }

    public List<Loan> list() { return repo.findAll(Sort.by(Sort.Direction.DESC, "id")); }

    @Cacheable("summary")
    public Summary summary() {
        return new Summary(repo.countByStatus(Loan.Status.PENDING),
                repo.countByStatus(Loan.Status.APPROVED), repo.approvedTotal());
    }

    @CacheEvict(value = "summary", allEntries = true)
    public Loan apply(String name, BigDecimal amount, int months) {
        return publish(repo.save(new Loan(name.trim(), amount, months, monthlyPayment(amount, months))));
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
