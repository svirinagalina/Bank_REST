package com.example.bankcards.dto.card;

import com.example.bankcards.entity.Card;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CardUpdateRequest {

    private Card.CardStatus status;
    private BigDecimal balance;
}
