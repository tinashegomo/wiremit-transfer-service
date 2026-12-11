package com.wiremit.transfers.service;

import com.wiremit.transfers.dto.request.RecipientRequestDTO;
import com.wiremit.transfers.dto.response.RecipientResponseDTO;
import com.wiremit.transfers.entity.Customer;
import com.wiremit.transfers.entity.Recipient;
import com.wiremit.transfers.exception.ResourceNotFoundException;
import com.wiremit.transfers.mapper.RecipientMapper;
import com.wiremit.transfers.repository.CustomerRepository;
import com.wiremit.transfers.repository.RecipientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RecipientService {

    private final RecipientRepository recipientRepository;
    private final CustomerRepository customerRepository;
    private final RecipientMapper recipientMapper;


    /*
     * CREATE RECIPIENT FOR A CUSTOMER
     */
    public RecipientResponseDTO createRecipient(
            UUID customerId,
            RecipientRequestDTO requestDTO
    ) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));


        Recipient recipient = recipientMapper.toEntity(requestDTO);

        recipient.setCustomer(customer);

        Recipient savedRecipient = recipientRepository.save(recipient);

        return recipientMapper.toResponse(savedRecipient);
    }


    /*
     * GET RECIPIENT BY ID
     */
    @Transactional(readOnly = true)
    public RecipientResponseDTO getRecipientById(
            UUID customerId,
            UUID recipientId
    ) {

        Recipient recipient = recipientRepository
                .findByRecipientIdAndCustomer_CustomerId(
                        recipientId,
                        customerId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Recipient not found for this customer"
                        ));

        return recipientMapper.toResponse(recipient);
    }

    /*
     * GET ALL RECIPIENTS BELONGING TO A CUSTOMER
     */
    @Transactional(readOnly = true)
    public List<RecipientResponseDTO> getRecipientsByCustomerId(UUID customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }

        List<Recipient> recipients = recipientRepository.findByCustomer_CustomerId(customerId);

        return recipientMapper.toResponseList(recipients);
    }

}
