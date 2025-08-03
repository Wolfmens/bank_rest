package com.example.bankcards.controller;

import com.example.bankcards.dto.answer.TransactionBankAnswer;
import com.example.bankcards.dto.request.TransactionBankRequest;
import com.example.bankcards.entity.BankTransaction;
import com.example.bankcards.service.BankTransatcionService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/bank/transaction")
@RequiredArgsConstructor
public class BankTransactionController {

    private final BankTransatcionService bankTransatcionService;

    @Operation(
            summary = "Трансфер суммы с одной карты на другую в рамках одного пользователя"
    )
    @PostMapping
    public TransactionBankAnswer transferMoney(@Valid @RequestBody TransactionBankRequest request,
                                               @AuthenticationPrincipal UserDetails userDetails) {
        return bankTransatcionService.transferMoney(request, userDetails);
    }
}
