package com.demo.loan;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    public record Application(
            @NotBlank @Size(max = 100) String customerName,
            @NotNull @DecimalMin("5000") @DecimalMax("5000000") @Digits(integer = 7, fraction = 2) BigDecimal amount,
            @Min(1) @Max(36) int months) {}
    public record Decision(@NotNull Loan.Status status) {}

    private final LoanService service;

    public LoanController(LoanService service) { this.service = service; }

    @GetMapping public List<Loan> list() { return service.list(); }

    @GetMapping("/summary") public LoanService.Summary summary() { return service.summary(); }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Loan apply(@Valid @RequestBody Application a) {
        return service.apply(a.customerName(), a.amount(), a.months());
    }

    @PatchMapping("/{id}")
    public Loan decide(@PathVariable Long id, @Valid @RequestBody Decision d) {
        return service.decide(id, d.status());
    }

    @ExceptionHandler(NoSuchElementException.class)
    ProblemDetail notFound(Exception e) { return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage()); }

    @ExceptionHandler({IllegalStateException.class, OptimisticLockingFailureException.class})
    ProblemDetail conflict(Exception e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "This loan has already been decided. Refresh the list.");
    }
}
