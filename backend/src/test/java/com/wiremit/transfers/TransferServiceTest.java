
package com.wiremit.transfers;

import com.wiremit.transfers.dto.request.TransferRequestDTO;
import com.wiremit.transfers.entity.Customer;
import com.wiremit.transfers.entity.Recipient;
import com.wiremit.transfers.entity.Transfer;
import com.wiremit.transfers.enums.TransferStatus;
import com.wiremit.transfers.exception.InvalidTransferException;
import com.wiremit.transfers.exception.ResourceNotFoundException;
import com.wiremit.transfers.exception.TransferCancellationException;
import com.wiremit.transfers.mapper.TransferMapper;
import com.wiremit.transfers.repository.CustomerRepository;
import com.wiremit.transfers.repository.RecipientRepository;
import com.wiremit.transfers.repository.TransferRepository;
import com.wiremit.transfers.service.FeeCalculationService;
import com.wiremit.transfers.service.TransferService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RecipientRepository recipientRepository;

    @Mock
    private TransferMapper transferMapper;

    @Mock
    private FeeCalculationService feeCalculationService;

    @InjectMocks
    private TransferService transferService;

    private UUID customerId;
    private UUID recipientId;

    private Customer customer;
    private Recipient recipient;

    @BeforeEach
    void setUp() {

        customerId = UUID.randomUUID();
        recipientId = UUID.randomUUID();

        customer = mock(Customer.class);
        recipient = mock(Recipient.class);
    }

    // 1. Successfully create a transfer

    @Test
    void shouldCreateTransferSuccessfully() {

        TransferRequestDTO request = new TransferRequestDTO(
                customerId,
                recipientId,
                new BigDecimal("50.00")
        );

        when(customer.getCustomerId()).thenReturn(customerId);
        when(recipient.getCustomer()).thenReturn(customer);

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(recipientRepository.findById(recipientId))
                .thenReturn(Optional.of(recipient));

        when(feeCalculationService.calculateFee(new BigDecimal("50.00")))
                .thenReturn(new BigDecimal("2.00"));

        when(transferRepository.save(any(Transfer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        transferService.createTransfer(request);

        ArgumentCaptor<Transfer> captor =
                ArgumentCaptor.forClass(Transfer.class);

        verify(transferRepository).save(captor.capture());

        Transfer savedTransfer = captor.getValue();

        assertEquals(customer, savedTransfer.getCustomer());
        assertEquals(recipient, savedTransfer.getRecipient());

        assertEquals(new BigDecimal("50.00"), savedTransfer.getAmount());
        assertEquals(new BigDecimal("2.00"), savedTransfer.getFee());
        assertEquals(new BigDecimal("52.00"), savedTransfer.getTotal());

        assertEquals(TransferStatus.PENDING, savedTransfer.getStatus());
    }

    // 2. Customer does not exist

    @Test
    void shouldThrowExceptionWhenCustomerDoesNotExist() {

        TransferRequestDTO request = new TransferRequestDTO(
                customerId,
                recipientId,
                new BigDecimal("50.00")
        );

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> transferService.createTransfer(request)
        );

        verify(transferRepository, never()).save(any());
    }

    // 3. Recipient does not exist

    @Test
    void shouldThrowExceptionWhenRecipientDoesNotExist() {

        TransferRequestDTO request = new TransferRequestDTO(
                customerId,
                recipientId,
                new BigDecimal("50.00")
        );

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(recipientRepository.findById(recipientId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> transferService.createTransfer(request)
        );

        verify(transferRepository, never()).save(any());
    }

    // 4. Recipient belongs to another customer

    @Test
    void shouldRejectRecipientBelongingToAnotherCustomer() {

        UUID anotherCustomerId = UUID.randomUUID();

        Customer anotherCustomer = mock(Customer.class);

        when(customer.getCustomerId()).thenReturn(customerId);
        when(anotherCustomer.getCustomerId()).thenReturn(anotherCustomerId);
        when(recipient.getCustomer()).thenReturn(anotherCustomer);

        TransferRequestDTO request = new TransferRequestDTO(
                customerId,
                recipientId,
                new BigDecimal("50.00")
        );

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(recipientRepository.findById(recipientId))
                .thenReturn(Optional.of(recipient));

        assertThrows(
                InvalidTransferException.class,
                () -> transferService.createTransfer(request)
        );

        verify(transferRepository, never()).save(any());
    }

    // 5. Amount below minimum

    @Test
    void shouldRejectAmountBelowMinimum() {

        TransferRequestDTO request = new TransferRequestDTO(
                customerId,
                recipientId,
                new BigDecimal("5.00")
        );

        when(customer.getCustomerId()).thenReturn(customerId);
        when(recipient.getCustomer()).thenReturn(customer);

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(recipientRepository.findById(recipientId))
                .thenReturn(Optional.of(recipient));

        assertThrows(
                InvalidTransferException.class,
                () -> transferService.createTransfer(request)
        );

        verify(transferRepository, never()).save(any());
    }

    // 6. Amount above maximum

    @Test
    void shouldRejectAmountAboveMaximum() {

        TransferRequestDTO request = new TransferRequestDTO(
                customerId,
                recipientId,
                new BigDecimal("1500.00")
        );

        when(customer.getCustomerId()).thenReturn(customerId);
        when(recipient.getCustomer()).thenReturn(customer);

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(recipientRepository.findById(recipientId))
                .thenReturn(Optional.of(recipient));

        assertThrows(
                InvalidTransferException.class,
                () -> transferService.createTransfer(request)
        );

        verify(transferRepository, never()).save(any());
    }

    // 7. Amount has more than two decimal places

    @Test
    void shouldRejectAmountWithMoreThanTwoDecimalPlaces() {

        TransferRequestDTO request = new TransferRequestDTO(
                customerId,
                recipientId,
                new BigDecimal("50.123")
        );

        when(customer.getCustomerId()).thenReturn(customerId);
        when(recipient.getCustomer()).thenReturn(customer);

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(recipientRepository.findById(recipientId))
                .thenReturn(Optional.of(recipient));

        assertThrows(
                InvalidTransferException.class,
                () -> transferService.createTransfer(request)
        );

        verify(transferRepository, never()).save(any());
    }

    // 8. Successfully cancel a pending transfer

    @Test
    void shouldCancelPendingTransferSuccessfully() {

        UUID transferId = UUID.randomUUID();

        Transfer transfer = mock(Transfer.class);

        when(transferRepository.findById(transferId))
                .thenReturn(Optional.of(transfer));

        when(transfer.getStatus())
                .thenReturn(TransferStatus.PENDING);

        when(transferRepository.save(transfer))
                .thenReturn(transfer);

        transferService.cancelTransfer(transferId);

        verify(transfer).setStatus(TransferStatus.CANCELLED);
        verify(transferRepository).save(transfer);
    }

    // 9. Cannot cancel a paid transfer

    @Test
    void shouldRejectCancellationOfPaidTransfer() {

        UUID transferId = UUID.randomUUID();

        Transfer transfer = mock(Transfer.class);

        when(transferRepository.findById(transferId))
                .thenReturn(Optional.of(transfer));

        when(transfer.getStatus())
                .thenReturn(TransferStatus.PAID);

        assertThrows(
                TransferCancellationException.class,
                () -> transferService.cancelTransfer(transferId)
        );

        verify(transferRepository, never()).save(any());
    }

    // 10. Transfer does not exist

    @Test
    void shouldThrowExceptionWhenTransferDoesNotExist() {

        UUID transferId = UUID.randomUUID();

        when(transferRepository.findById(transferId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> transferService.getTransferById(transferId)
        );
    }
}
