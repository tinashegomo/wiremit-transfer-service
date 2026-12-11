
package com.wiremit.transfers;

import com.wiremit.transfers.dto.request.CustomerRequestDTO;
import com.wiremit.transfers.dto.response.CustomerResponseDTO;
import com.wiremit.transfers.entity.Customer;
import com.wiremit.transfers.exception.DuplicateResourceException;
import com.wiremit.transfers.exception.ResourceNotFoundException;
import com.wiremit.transfers.mapper.CustomerMapper;
import com.wiremit.transfers.repository.CustomerRepository;
import com.wiremit.transfers.service.CustomerService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerService customerService;

    // 1. Successfully create a customer

    @Test
    void shouldCreateCustomerSuccessfully() {

        CustomerRequestDTO request = new CustomerRequestDTO(
                "John",
                "Moyo",
                "john@example.com"
        );

        UUID customerId = UUID.randomUUID();

        Customer customer = mock(Customer.class);

        CustomerResponseDTO response = new CustomerResponseDTO(
                customerId,
                "John",
                "Moyo",
                "john@example.com",
                null
        );

        when(customerRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.empty());

        when(customerMapper.toEntity(request))
                .thenReturn(customer);

        when(customerRepository.save(customer))
                .thenReturn(customer);

        when(customerMapper.toResponse(customer))
                .thenReturn(response);

        CustomerResponseDTO result = customerService.createCustomer(request);

        assertNotNull(result);
        assertEquals(customerId, result.customerId());
        assertEquals("John", result.firstName());
        assertEquals("Moyo", result.lastName());
        assertEquals("john@example.com", result.email());

        verify(customerRepository).save(customer);
    }

    // 2. Reject duplicate email

    @Test
    void shouldRejectCustomerWithDuplicateEmail() {

        CustomerRequestDTO request = new CustomerRequestDTO(
                "John",
                "Moyo",
                "john@example.com"
        );

        when(customerRepository.findByEmail("john@example.com"))
                .thenReturn(Optional.of(mock(Customer.class)));

        assertThrows(
                DuplicateResourceException.class,
                () -> customerService.createCustomer(request)
        );

        verify(customerRepository, never()).save(any());
    }

    // 3. Successfully retrieve a customer

    @Test
    void shouldGetCustomerSuccessfully() {

        UUID customerId = UUID.randomUUID();

        Customer customer = mock(Customer.class);

        CustomerResponseDTO response = new CustomerResponseDTO(
                customerId,
                "John",
                "Moyo",
                "john@example.com",
                null
        );

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(customerMapper.toResponse(customer))
                .thenReturn(response);

        CustomerResponseDTO result =
                customerService.getCustomerById(customerId);

        assertNotNull(result);
        assertEquals(customerId, result.customerId());
        assertEquals("John", result.firstName());
        assertEquals("Moyo", result.lastName());
        assertEquals("john@example.com", result.email());
    }

    // 4. Reject retrieval of a missing customer

    @Test
    void shouldThrowExceptionWhenCustomerDoesNotExist() {

        UUID customerId = UUID.randomUUID();

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> customerService.getCustomerById(customerId)
        );
    }
}
