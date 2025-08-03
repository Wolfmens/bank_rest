package com.example.bankcards.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class TransactionBankId {

    private UUID userId;
    private UUID cardId;

}
