package com.wiremit.transfers.service;

import com.wiremit.transfers.dto.request.TransferRequestDTO;
import com.wiremit.transfers.dto.response.TransferResponseDTO;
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

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class TransferService {

    private final TransferRepository transferRepository;
    private final CustomerRepository customerRepository;
    private final RecipientRepository recipientRepository;

    private final TransferMapper transferMapper;
    private final FeeCalculationService feeCalculationService;

    private static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("10.00");
    private static final BigDecimal MAXIMUM_AMOUNT = new BigDecimal("1000.00");

    // 1. Create a transfer
    public TransferResponseDTO createTransfer(TransferRequestDTO requestDTO) {

        // Check whether the customer exists
        Customer customer = customerRepository.findById(requestDTO.customerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        // Check whether the recipient exists
        Recipient recipient = recipientRepository.findById(requestDTO.recipientId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Recipient not found"));

        // Make sure the recipient belongs to this customer
        if (!recipient.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
            throw new InvalidTransferException(
                    "Recipient does not belong to this customer");
        }

        // Validate the transfer amount
        BigDecimal amount = requestDTO.amount();

        if (amount.compareTo(MINIMUM_AMOUNT) < 0 ||
                amount.compareTo(MAXIMUM_AMOUNT) > 0) {
            throw new InvalidTransferException(
                    "Transfer amount must be between USD 10 and USD 1000");
        }

        if (amount.scale() > 2) {
            throw new InvalidTransferException(
                    "Transfer amount cannot have more than 2 decimal places");
        }

        // Calculate the fee
        BigDecimal fee = feeCalculationService.calculateFee(amount);

        // Calculate the total amount the customer pays
        BigDecimal total = amount.add(fee).setScale(2, RoundingMode.HALF_UP);

        // Create the transfer entity
        Transfer transfer = new Transfer();

        transfer.setCustomer(customer);
        transfer.setRecipient(recipient);
        transfer.setAmount(amount);
        transfer.setFee(fee);
        transfer.setTotal(total);
        transfer.setStatus(TransferStatus.PENDING);

        // Save the transfer
        Transfer savedTransfer = transferRepository.save(transfer);

        return transferMapper.toResponse(savedTransfer);
    }

    // 2. Get a transfer by ID
    @Transactional(readOnly = true)
    public TransferResponseDTO getTransferById(UUID transferId) {

        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transfer not found"));

        return transferMapper.toResponse(transfer);
    }

    // 3. Cancel a transfer
    public TransferResponseDTO cancelTransfer(UUID transferId) {

        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Transfer not found"));

        // Only PENDING transfers can be cancelled
        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new TransferCancellationException(
                    "Only pending transfers can be cancelled");
        }

        transfer.setStatus(TransferStatus.CANCELLED);

        Transfer updatedTransfer = transferRepository.save(transfer);

        return transferMapper.toResponse(updatedTransfer);
    }

    // 4. Get a customer's transfers, optionally filtered by status
    @Transactional(readOnly = true)
    public List<TransferResponseDTO> getCustomerTransfers(
            UUID customerId,
            TransferStatus status) {

        // Check whether the customer exists
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }

        List<Transfer> transfers;

        if (status == null) {
            // Return all transfers, newest first
            transfers = transferRepository
                    .findByCustomer_CustomerIdOrderByCreatedAtDesc(customerId);
        } else {
            // Return transfers matching the requested status
            transfers = transferRepository
                    .findByCustomer_CustomerIdAndStatusOrderByCreatedAtDesc(
                            customerId, status);
        }

        return transferMapper.toResponseList(transfers);
    }
}
