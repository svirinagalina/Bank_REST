package com.example.bankcards.controller;

import com.example.bankcards.dto.card.CardCreateRequest;
import com.example.bankcards.dto.card.CardResponse;
import com.example.bankcards.dto.card.CardUpdateRequest;
import com.example.bankcards.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponse> createCard(@Valid @RequestBody CardCreateRequest request,
                                                     Authentication authentication) {
        return ResponseEntity.ok(cardService.createCard(request, authentication));
    }

    @GetMapping("/my")
    public ResponseEntity<Page<CardResponse>> getMyCards(Pageable pageable, Authentication authentication) {
        return ResponseEntity.ok(cardService.getMyCards(authentication, pageable));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<CardResponse>> getAllCards(Pageable pageable) {
        return ResponseEntity.ok(cardService.getAllCards(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CardResponse> getCardById(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(cardService.getCardById(id, authentication));
    }

    @PutMapping("/{id}/block")
    public ResponseEntity<CardResponse> blockCard(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(cardService.blockCard(id, authentication));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CardResponse> activateCard(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.activateCard(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CardResponse> updateCard(@PathVariable Long id,
                                                     @Valid @RequestBody CardUpdateRequest request,
                                                     Authentication authentication) {
        return ResponseEntity.ok(cardService.updateCard(id, request, authentication));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<BigDecimal> getCardBalance(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(cardService.getCardBalance(id, authentication));
    }
}
