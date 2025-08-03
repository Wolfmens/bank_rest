package com.example.bankcards.dto.answer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionBankAnswer {

    private CardAnswerDto fromCard;
    private CardAnswerDto toCard;
    private boolean success;
    private String errorMessage;
    private LocalDateTime timestamp;
}
