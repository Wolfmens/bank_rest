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
public class CardAnswerDto {

    private UUID id;
    private String maskCard;
    private UUID userId;
    private String validityMonth;
    private String validityYear;
    private String status;
    private BigDecimal balance;
}
