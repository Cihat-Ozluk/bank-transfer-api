package com.cihatozluk.banktransfer.service;

import com.cihatozluk.banktransfer.repository.AccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountNumberGeneratorTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountNumberGenerator accountNumberGenerator;

    @Test
    void generatingUniqueNumberAtOnceTest() {
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(false);
        String number = accountNumberGenerator.generate();

        assertTrue(number.matches("\\d{10}"));
        verify(accountRepository, times(1)).existsByAccountNumber(anyString());
    }

    @Test
    void retryAfterConflictTest() {
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(true).thenReturn(false);
        String number = accountNumberGenerator.generate();

        assertTrue(number.matches("\\d{10}"));
        verify(accountRepository, times(2)).existsByAccountNumber(anyString());
    }

    @Test
    void throwsExceptionAfterFiveTryTest() {
        when(accountRepository.existsByAccountNumber(anyString())).thenReturn(true);

        Exception exc = assertThrows(IllegalStateException.class, () -> accountNumberGenerator.generate());
        assertEquals("Could not generate a unique account number", exc.getMessage());
        verify(accountRepository, times(5)).existsByAccountNumber(anyString());
    }
}
