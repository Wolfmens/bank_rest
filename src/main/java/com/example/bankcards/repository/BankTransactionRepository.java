package com.example.bankcards.repository;

import com.example.bankcards.entity.BankTransaction;
import com.example.bankcards.entity.TransactionBankId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, TransactionBankId> {
}
