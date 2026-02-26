package com.example.bankcards.dto.card;

import com.example.bankcards.entity.Card;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardResponse {

    private Long id;
    private String maskedCardNumber;
    private String cardHolderName;
    private LocalDate expirationDate;
    private Card.CardStatus status;
    private BigDecimal balance;
}
