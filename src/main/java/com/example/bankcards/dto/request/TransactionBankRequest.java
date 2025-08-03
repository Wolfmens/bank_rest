package com.example.bankcards.dto.request;

import jakarta.validation.constraints.NotNull;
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
public class TransactionBankRequest {

    @NotNull
    private UUID toCardId;
    @NotNull
    private UUID fromCardId;
    @NotNull
    private BigDecimal amount;

}
