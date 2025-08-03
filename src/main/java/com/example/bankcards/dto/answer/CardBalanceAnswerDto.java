package com.example.bankcards.dto.answer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CardBalanceAnswerDto {

    private UUID id;
    private String cardNumber;
    private BigDecimal balance;
}
