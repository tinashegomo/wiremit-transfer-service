package com.wiremit.transfers;

import com.wiremit.transfers.dto.request.RecipientRequestDTO;
import com.wiremit.transfers.dto.response.RecipientResponseDTO;
import com.wiremit.transfers.entity.Customer;
import com.wiremit.transfers.entity.Recipient;
import com.wiremit.transfers.exception.ResourceNotFoundException;
import com.wiremit.transfers.mapper.RecipientMapper;
import com.wiremit.transfers.repository.CustomerRepository;
import com.wiremit.transfers.repository.RecipientRepository;
import com.wiremit.transfers.service.RecipientService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipientServiceTest {

    @Mock
    private RecipientRepository recipientRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RecipientMapper recipientMapper;

    @InjectMocks
    private RecipientService recipientService;

    // 1. Successfully create a recipient

    @Test
    void shouldCreateRecipientSuccessfully() {

        UUID customerId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();

        Customer customer = mock(Customer.class);
        Recipient recipient = mock(Recipient.class);

        RecipientRequestDTO request = new RecipientRequestDTO(
                "Alice",
                "Moyo",
                "alice@example.com",
                "0771234567"
        );

        RecipientResponseDTO response = new RecipientResponseDTO(
                recipientId,
                customerId,
                "Alice",
                "Moyo",
                "alice@example.com",
                "0771234567",
                null
        );

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(recipientMapper.toEntity(request))
                .thenReturn(recipient);

        when(recipientRepository.save(recipient))
                .thenReturn(recipient);

        when(recipientMapper.toResponse(recipient))
                .thenReturn(response);

        RecipientResponseDTO result =
                recipientService.createRecipient(customerId, request);

        assertNotNull(result);
        assertEquals(recipientId, result.recipientId());
        assertEquals(customerId, result.customerId());
        assertEquals("Alice", result.firstName());

        verify(recipient).setCustomer(customer);
        verify(recipientRepository).save(recipient);
    }

    // 2. Reject creation when customer does not exist

    @Test
    void shouldRejectRecipientCreationWhenCustomerDoesNotExist() {

        UUID customerId = UUID.randomUUID();

        RecipientRequestDTO request = new RecipientRequestDTO(
                "Alice",
                "Moyo",
                "alice@example.com",
                "0771234567"
        );

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> recipientService.createRecipient(customerId, request)
        );

        verify(recipientRepository, never()).save(any());
    }

    // 3. Successfully retrieve a recipient

    @Test
    void shouldGetRecipientSuccessfully() {

        UUID customerId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();

        Recipient recipient = mock(Recipient.class);

        RecipientResponseDTO response = new RecipientResponseDTO(
                recipientId,
                customerId,
                "Alice",
                "Moyo",
                "alice@example.com",
                "0771234567",
                null
        );

        when(recipientRepository.findByRecipientIdAndCustomer_CustomerId(
                recipientId, customerId))
                .thenReturn(Optional.of(recipient));

        when(recipientMapper.toResponse(recipient))
                .thenReturn(response);

        RecipientResponseDTO result =
                recipientService.getRecipientById(customerId, recipientId);

        assertNotNull(result);
        assertEquals(recipientId, result.recipientId());
        assertEquals(customerId, result.customerId());
        assertEquals("Alice", result.firstName());
    }

    // 4. Reject access to a recipient belonging to another customer

    @Test
    void shouldRejectRecipientNotBelongingToCustomer() {

        UUID customerId = UUID.randomUUID();
        UUID recipientId = UUID.randomUUID();

        when(recipientRepository.findByRecipientIdAndCustomer_CustomerId(
                recipientId, customerId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> recipientService.getRecipientById(customerId, recipientId)
        );

        verify(recipientMapper, never()).toResponse(any());
    }

    // 5. Successfully retrieve all recipients for a customer

    @Test
    void shouldGetAllRecipientsForCustomer() {

        UUID customerId = UUID.randomUUID();

        Recipient recipient1 = mock(Recipient.class);
        Recipient recipient2 = mock(Recipient.class);

        RecipientResponseDTO response1 = mock(RecipientResponseDTO.class);
        RecipientResponseDTO response2 = mock(RecipientResponseDTO.class);

        List<Recipient> recipients = List.of(recipient1, recipient2);

        List<RecipientResponseDTO> responses =
                List.of(response1, response2);

        when(customerRepository.existsById(customerId))
                .thenReturn(true);

        when(recipientRepository.findByCustomer_CustomerId(customerId))
                .thenReturn(recipients);

        when(recipientMapper.toResponseList(recipients))
                .thenReturn(responses);

        List<RecipientResponseDTO> result =
                recipientService.getRecipientsByCustomerId(customerId);

        assertEquals(2, result.size());

        verify(recipientRepository).findByCustomer_CustomerId(customerId);
    }

    // 6. Reject retrieval when customer does not exist

    @Test
    void shouldRejectRetrievingRecipientsForMissingCustomer() {

        UUID customerId = UUID.randomUUID();

        when(customerRepository.existsById(customerId))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> recipientService.getRecipientsByCustomerId(customerId)
        );

        verify(recipientRepository, never())
                .findByCustomer_CustomerId(any());
    }
}
