package com.example.bankcards.service;

import com.example.bankcards.dto.transaction.TransactionResponse;
import com.example.bankcards.dto.transaction.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardBlockedException;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.exception.UnauthorizedException;
import com.example.bankcards.repository.TransactionRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardEncryptionUtil;
import com.example.bankcards.util.CardMaskingUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CardService cardService;
    private final CardEncryptionUtil encryptionUtil;

    @Transactional
    public TransactionResponse transfer(TransferRequest request, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Card fromCard = cardService.getCardEntity(request.getFromCardId());
        Card toCard = cardService.getCardEntity(request.getToCardId());

        if (!fromCard.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't own the source card");
        }

        if (!toCard.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't own the destination card");
        }

        if (fromCard.getStatus() != Card.CardStatus.ACTIVE) {
            throw new CardBlockedException("Source card is not active");
        }

        if (toCard.getStatus() != Card.CardStatus.ACTIVE) {
            throw new CardBlockedException("Destination card is not active");
        }

        if (fromCard.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientFundsException("Insufficient funds on source card");
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(request.getAmount()));
        toCard.setBalance(toCard.getBalance().add(request.getAmount()));

        Transaction transaction = Transaction.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(request.getAmount())
                .status(Transaction.TransactionStatus.SUCCESS)
                .description(request.getDescription())
                .build();

        transaction = transactionRepository.save(transaction);

        return mapToResponse(transaction);
    }

    public Page<TransactionResponse> getTransactionHistory(Authentication authentication, Pageable pageable) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return transactionRepository.findByUserId(user.getId(), pageable)
                .map(this::mapToResponse);
    }

    private TransactionResponse mapToResponse(Transaction transaction) {
        String fromCardNumber = encryptionUtil.decrypt(transaction.getFromCard().getEncryptedCardNumber());
        String toCardNumber = encryptionUtil.decrypt(transaction.getToCard().getEncryptedCardNumber());

        return TransactionResponse.builder()
                .id(transaction.getId())
                .fromCardMasked(CardMaskingUtil.maskCardNumber(fromCardNumber))
                .toCardMasked(CardMaskingUtil.maskCardNumber(toCardNumber))
                .amount(transaction.getAmount())
                .status(transaction.getStatus())
                .description(transaction.getDescription())
                .transactionDate(transaction.getTransactionDate())
                .build();
    }
}
