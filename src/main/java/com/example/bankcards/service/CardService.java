package com.example.bankcards.service;

import com.example.bankcards.dto.card.CardCreateRequest;
import com.example.bankcards.dto.card.CardResponse;
import com.example.bankcards.dto.card.CardUpdateRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardBlockedException;
import com.example.bankcards.exception.InvalidCardNumberException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.exception.UnauthorizedException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardEncryptionUtil;
import com.example.bankcards.util.CardMaskingUtil;
import com.example.bankcards.util.CardNumberValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardEncryptionUtil encryptionUtil;

    @Transactional
    public CardResponse createCard(CardCreateRequest request, Authentication authentication) {
        if (!CardNumberValidator.isValid(request.getCardNumber())) {
            throw new InvalidCardNumberException("Invalid card number");
        }

        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        User user;
        if (isAdmin && request.getUserId() != null) {
            user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        } else if (isAdmin) {
            user = userRepository.findByUsername(authentication.getName())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        } else {
            throw new UnauthorizedException("Only admins can create cards");
        }

        String encryptedCardNumber = encryptionUtil.encrypt(request.getCardNumber());

        Card card = Card.builder()
                .encryptedCardNumber(encryptedCardNumber)
                .cardHolderName(request.getHolderName())
                .expirationDate(request.getExpirationDate())
                .status(Card.CardStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .user(user)
                .build();

        card = cardRepository.save(card);

        return mapToResponse(card);
    }

    public Page<CardResponse> getMyCards(Authentication authentication, Pageable pageable) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return cardRepository.findByUserId(user.getId(), pageable)
                .map(this::mapToResponse);
    }

    public Page<CardResponse> getAllCards(Pageable pageable) {
        return cardRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    public CardResponse getCardById(Long cardId, Authentication authentication) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        validateCardAccess(card, authentication);

        return mapToResponse(card);
    }

    @Transactional
    public CardResponse blockCard(Long cardId, Authentication authentication) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        validateCardAccess(card, authentication);

        card.setStatus(Card.CardStatus.BLOCKED);
        card = cardRepository.save(card);

        return mapToResponse(card);
    }

    @Transactional
    public CardResponse activateCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        card.setStatus(Card.CardStatus.ACTIVE);
        card = cardRepository.save(card);

        return mapToResponse(card);
    }

    @Transactional
    public CardResponse updateCard(Long cardId, CardUpdateRequest request, Authentication authentication) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        if (!isAdmin) {
            validateCardOwnership(card, authentication);
        }

        if (request.getStatus() != null) {
            if (!isAdmin) {
                throw new UnauthorizedException("Only admins can change card status");
            }
            card.setStatus(request.getStatus());
        }

        if (request.getBalance() != null) {
            if (!isAdmin) {
                throw new UnauthorizedException("Only admins can change card balance");
            }
            card.setBalance(request.getBalance());
        }

        card = cardRepository.save(card);

        return mapToResponse(card);
    }

    @Transactional
    public void deleteCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        cardRepository.delete(card);
    }

    public BigDecimal getCardBalance(Long cardId, Authentication authentication) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        validateCardOwnership(card, authentication);

        return card.getBalance();
    }

    private void validateCardAccess(Card card, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        if (!isAdmin) {
            validateCardOwnership(card, authentication);
        }
    }

    private void validateCardOwnership(Card card, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!card.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this card");
        }
    }

    private CardResponse mapToResponse(Card card) {
        String decryptedCardNumber = encryptionUtil.decrypt(card.getEncryptedCardNumber());
        String maskedCardNumber = CardMaskingUtil.maskCardNumber(decryptedCardNumber);

        return CardResponse.builder()
                .id(card.getId())
                .maskedCardNumber(maskedCardNumber)
                .cardHolderName(card.getCardHolderName())
                .expirationDate(card.getExpirationDate())
                .status(card.getStatus())
                .balance(card.getBalance())
                .build();
    }

    public Card getCardEntity(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found"));
    }
}
