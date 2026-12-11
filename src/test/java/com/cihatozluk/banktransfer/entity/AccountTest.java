package com.cihatozluk.banktransfer.entity;

import com.cihatozluk.banktransfer.exception.InsufficientBalanceException;
import com.cihatozluk.banktransfer.exception.InvalidAmountException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class AccountTest {

    private Account account;

    @BeforeEach
    public void beforeEach() {
        account = new Account("1234567890", Currency.TRY, null);
    }

    @Test
    public void checkBalanceZeroForNewAccount() {
        assertEquals(0, BigDecimal.ZERO.compareTo(account.getBalance()));
    }

    @Test
    public void depositTest() {
        account.deposit(new BigDecimal("10"));
        assertTrue(account.getBalance().compareTo(new BigDecimal(10)) == 0);
    }

    @Test
    public void withdrawTest() {

        account.deposit(new BigDecimal("10"));
        account.withdraw(new BigDecimal("5"));
        assertTrue(account.getBalance().compareTo(new BigDecimal("5")) == 0);
    }

    @Test
    public void allBalanceWithdrawableTest() {
        account.deposit(new BigDecimal(10));
        account.withdraw(new BigDecimal(10));

        assertTrue(account.getBalance().compareTo(new BigDecimal(0)) == 0);
    }

    @Test
    public void insufficientBalanceTest() {
        account.deposit(new BigDecimal(10));
        assertThrows(InsufficientBalanceException.class, () -> account.withdraw(new BigDecimal(15)));
        assertTrue(account.getBalance().compareTo(new BigDecimal(10)) == 0);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-0.01"})
    public void depositInvalidAmountExceptionTest(BigDecimal amount) {
        Exception exc = assertThrows(InvalidAmountException.class, () -> account.deposit(amount));
        assertEquals("Amount must be positive", exc.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "-0.01"})
    public void withdrawInvalidAmountExceptionTest(BigDecimal amount) {
        Exception exc = assertThrows(InvalidAmountException.class, () -> account.withdraw(amount));
        assertEquals("Amount must be positive", exc.getMessage());
    }

    @Test
    public void depositNullInvalidAmountExceptionTest() {
        Exception exc = assertThrows(InvalidAmountException.class, () -> account.deposit(null));
        assertEquals("Amount is required", exc.getMessage());
    }

    @Test
    public void withdrawNullInvalidAmountExceptionTest() {
        Exception exc = assertThrows(InvalidAmountException.class, () -> account.withdraw(null));
        assertEquals("Amount is required", exc.getMessage());
    }
}
