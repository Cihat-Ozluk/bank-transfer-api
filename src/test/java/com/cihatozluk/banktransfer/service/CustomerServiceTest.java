package com.cihatozluk.banktransfer.service;

import com.cihatozluk.banktransfer.dto.CreateCustomerRequest;
import com.cihatozluk.banktransfer.dto.CustomerResponse;
import com.cihatozluk.banktransfer.entity.Customer;
import com.cihatozluk.banktransfer.exception.CustomerNotFoundException;
import com.cihatozluk.banktransfer.exception.EmailAlreadyExistsException;
import com.cihatozluk.banktransfer.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createSuccessfulTest() {
        when(customerRepository.existsByEmail("ali@example.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateCustomerRequest customerRequest = new CreateCustomerRequest
                ("Ali", "Hos", "  Ali@Example.COM  ");

        CustomerResponse customerResponse = customerService.create(customerRequest);

        assertEquals("Ali", customerResponse.firstName());
        assertEquals("Hos", customerResponse.lastName());
        assertEquals("ali@example.com", customerResponse.email());

        verify(customerRepository, times(1)).save(any(Customer.class));
    }

    @Test
    void createFailTest() {
        when(customerRepository.existsByEmail("ali@example.com")).thenReturn(true);

        CreateCustomerRequest customerRequest = new CreateCustomerRequest
                ("Ali", "Hos", "  Ali@Example.COM  ");

        assertThrows(EmailAlreadyExistsException.class, () -> customerService.create(customerRequest));
        verify(customerRepository, never()).save(any(Customer.class));
    }

    @Test
    void getByIdCustomerFoundTest() {
        when(customerRepository.findById(1234567890L)).thenReturn(Optional.of(
                new Customer("Ali", "Hos", "ali@example.com")));

        CustomerResponse customerResponse = customerService.getById(1234567890L);

        assertEquals("Ali", customerResponse.firstName());
        assertEquals("Hos", customerResponse.lastName());
        assertEquals("ali@example.com", customerResponse.email());
    }

    @Test
    void getByIdCustomerNotFoundTest() {
        when(customerRepository.findById(1234567890L)).thenReturn(Optional.empty());
        assertThrows(CustomerNotFoundException.class, () -> customerService.getById(1234567890L));
    }
}
