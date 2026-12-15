package com.day2;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TransactionManagerTest {
    private TransactionManager app;
    private LocalDate today;

    @BeforeEach
    void setup() {
        app = new TransactionManager();
        today = LocalDate.now();
    }

    @Test
    void customerRegistrationAndOptionalLookup() {
        app.registerCustomer(101, "  Naveen Kumar  ");
        assertTrue(app.findCustomer(101).isPresent());
        assertEquals("Naveen Kumar", app.findCustomer(101).orElseThrow().name());
        assertTrue(app.findCustomer(999).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> app.registerCustomer(101, "Kumar"));
        assertThrows(IllegalArgumentException.class, () -> app.registerCustomer(102, null));
        assertThrows(IllegalArgumentException.class, () -> app.registerCustomer(102, ""));
        assertThrows(IllegalArgumentException.class, () -> app.registerCustomer(0, "Naveen"));
    }

    @Test
    void historyAndNetBalance() {
        app.registerCustomer(101, "Naveen");
        app.registerCustomer(102, "Kumar");
        assertTrue(app.getHistory(101).isEmpty());
        app.addTransaction(101, 1001, today, "CREDIT", new BigDecimal("500"));
        app.addTransaction(101, 1002, today, "DEBIT", new BigDecimal("120.25"));
        app.addTransaction(102, 1003, today, "CREDIT", new BigDecimal("80"));
        app.addTransaction(102, 1004, today, "DEBIT", new BigDecimal("200"));
        List<TransactionManager.Transaction> list = app.getHistory(101);
        assertEquals(2, list.size());
        assertEquals(new BigDecimal("379.75"), app.netBalance(list));
        assertEquals(new BigDecimal("-120.00"), app.netBalance(app.getHistory(102)));
    }

    @Test
    void invalidTransactions() {
        assertThrows(IllegalArgumentException.class, () -> app.addTransaction(999, 1, today, "CREDIT", BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> app.getHistory(999));
        app.registerCustomer(101, "Naveen");
        assertThrows(IllegalArgumentException.class, () -> app.addTransaction(101, 1, today, "CASH", BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> app.addTransaction(101, 1, today, "CREDIT", BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> app.addTransaction(101, 1, today, "DEBIT", new BigDecimal("-5")));
        assertThrows(IllegalArgumentException.class, () -> app.addTransaction(101, 1, today, "CREDIT", new BigDecimal("1.234")));
        assertThrows(IllegalArgumentException.class, () -> app.addTransaction(101, 1, null, "CREDIT", BigDecimal.TEN));
        assertThrows(IllegalArgumentException.class, () -> app.addTransaction(101, 1, today.plusDays(1), "CREDIT", BigDecimal.TEN));
        app.addTransaction(101, 1, today, "CREDIT", BigDecimal.TEN);
        assertThrows(IllegalArgumentException.class, () -> app.addTransaction(101, 1, today, "DEBIT", BigDecimal.ONE));
    }
}