package com.demo.loan;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class LoanServiceTest {
    @Test void calculatesAmortisedPayment() {
        assertEquals(new BigDecimal("11698.46"), LoanService.monthlyPayment(new BigDecimal("120000"), 12));
    }

    @Test void cannotDecideTwice() {
        Loan loan = new Loan("Ada", BigDecimal.TEN, 1, BigDecimal.TEN);
        loan.decide(Loan.Status.APPROVED);
        assertThrows(IllegalStateException.class, () -> loan.decide(Loan.Status.REJECTED));
    }
}
