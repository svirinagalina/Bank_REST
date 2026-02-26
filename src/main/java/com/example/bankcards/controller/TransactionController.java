package com.example.bankcards.controller;

import com.example.bankcards.dto.transaction.TransactionResponse;
import com.example.bankcards.dto.transaction.TransferRequest;
import com.example.bankcards.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request,
                                                         Authentication authentication) {
        return ResponseEntity.ok(transactionService.transfer(request, authentication));
    }

    @GetMapping("/my")
    public ResponseEntity<Page<TransactionResponse>> getTransactionHistory(Pageable pageable,
                                                                            Authentication authentication) {
        return ResponseEntity.ok(transactionService.getTransactionHistory(authentication, pageable));
    }
}
