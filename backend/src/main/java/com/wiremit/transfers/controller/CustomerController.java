package com.wiremit.transfers.controller;

import com.wiremit.transfers.dto.request.CustomerRequestDTO;
import com.wiremit.transfers.dto.response.CustomerResponseDTO;
import com.wiremit.transfers.dto.response.TransferResponseDTO;
import com.wiremit.transfers.enums.TransferStatus;
import com.wiremit.transfers.service.CustomerService;
import com.wiremit.transfers.service.TransferService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final TransferService transferService;

    // Create a customer
    @PostMapping
    public ResponseEntity<CustomerResponseDTO> createCustomer(
            @Valid @RequestBody CustomerRequestDTO requestDTO) {

        CustomerResponseDTO response = customerService.createCustomer(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get a customer by ID
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponseDTO> getCustomerById(
            @PathVariable UUID customerId) {

        return ResponseEntity.ok(customerService.getCustomerById(customerId));
    }

    // Get all customers
    @GetMapping
    public ResponseEntity<List<CustomerResponseDTO>> getAllCustomers() {

        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // Get a customer's transfers, optionally filtered by status
    @GetMapping("/{customerId}/transfers")
    public ResponseEntity<List<TransferResponseDTO>> getCustomerTransfers(
            @PathVariable UUID customerId,
            @RequestParam(required = false) TransferStatus status) {

        return ResponseEntity.ok(transferService.getCustomerTransfers(customerId, status));
    }
}
