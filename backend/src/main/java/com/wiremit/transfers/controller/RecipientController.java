package com.wiremit.transfers.controller;

import com.wiremit.transfers.dto.request.RecipientRequestDTO;
import com.wiremit.transfers.dto.response.RecipientResponseDTO;
import com.wiremit.transfers.service.RecipientService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/customers/{customerId}/recipients")
@RequiredArgsConstructor
public class RecipientController {

    private final RecipientService recipientService;

    // Create a recipient for a customer
    @PostMapping
    public ResponseEntity<RecipientResponseDTO> createRecipient(
            @PathVariable UUID customerId,
            @Valid @RequestBody RecipientRequestDTO requestDTO) {

        RecipientResponseDTO response = recipientService.createRecipient(customerId, requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get one recipient belonging to a customer
    @GetMapping("/{recipientId}")
    public ResponseEntity<RecipientResponseDTO> getRecipientById(
            @PathVariable UUID customerId,
            @PathVariable UUID recipientId) {

        return ResponseEntity.ok(recipientService.getRecipientById(customerId, recipientId));
    }

    // Get all recipients belonging to a customer
    @GetMapping
    public ResponseEntity<List<RecipientResponseDTO>> getRecipientsByCustomerId(
            @PathVariable UUID customerId) {

        return ResponseEntity.ok(recipientService.getRecipientsByCustomerId(customerId));
    }
}
