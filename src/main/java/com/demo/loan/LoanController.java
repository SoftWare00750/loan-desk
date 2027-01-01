package com.demo.loan;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    public record Application(
            @NotNull @DecimalMin("5000") @DecimalMax("5000000") @Digits(integer = 7, fraction = 2) BigDecimal amount,
            @Min(1) @Max(36) int months) {}
    public record Decision(@NotNull Loan.Status status) {}

    private final LoanService service;
    private final AccountRepository accounts;

    public LoanController(LoanService service, AccountRepository accounts) {
        this.service = service;
        this.accounts = accounts;
    }

    @GetMapping public List<Loan> list(Authentication auth) {
        boolean officer = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_OFFICER"));
        return service.list(auth.getName(), officer);
    }

    @GetMapping("/summary") public LoanService.Summary summary() { return service.summary(); }

    @GetMapping("/payments") public List<Payment> payments(Authentication auth) { return service.payments(auth.getName()); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Loan apply(@Valid @RequestBody Application a, Authentication auth) {
        String name = accounts.findByEmail(auth.getName()).orElseThrow().getName();
        return service.apply(auth.getName(), name, a.amount(), a.months());
    }

    @PostMapping("/{id}/pay")
    public Payment pay(@PathVariable Long id, Authentication auth) { return service.pay(id, auth.getName()); }

    @PatchMapping("/{id}")
    public Loan decide(@PathVariable Long id, @Valid @RequestBody Decision d) {
        return service.decide(id, d.status());
    }

    @ExceptionHandler(NoSuchElementException.class)
    ProblemDetail notFound(Exception e) { return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage()); }

    @ExceptionHandler({IllegalStateException.class, OptimisticLockingFailureException.class})
    ProblemDetail conflict(Exception e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "This loan has changed. Refresh and try again.");
    }
}
