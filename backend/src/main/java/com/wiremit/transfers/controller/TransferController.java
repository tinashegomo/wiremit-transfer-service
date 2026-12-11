package com.wiremit.transfers.controller;

import com.wiremit.transfers.dto.request.TransferRequestDTO;
import com.wiremit.transfers.dto.response.TransferResponseDTO;
import com.wiremit.transfers.enums.TransferStatus;
import com.wiremit.transfers.service.TransferService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    // Create a transfer
    @PostMapping
    public ResponseEntity<TransferResponseDTO> createTransfer(
            @Valid @RequestBody TransferRequestDTO requestDTO) {

        TransferResponseDTO response = transferService.createTransfer(requestDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get a transfer by ID
    @GetMapping("/{transferId}")
    public ResponseEntity<TransferResponseDTO> getTransferById(
            @PathVariable UUID transferId) {

        return ResponseEntity.ok(transferService.getTransferById(transferId));
    }

    // Cancel a transfer
    @PatchMapping("/{transferId}/cancel")
    public ResponseEntity<TransferResponseDTO> cancelTransfer(
            @PathVariable UUID transferId) {

        return ResponseEntity.ok(transferService.cancelTransfer(transferId));
    }
}
