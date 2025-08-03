package com.example.bankcards.service;

import com.example.bankcards.dto.answer.CardAnswerDto;
import com.example.bankcards.dto.answer.TransactionBankAnswer;
import com.example.bankcards.dto.request.TransactionBankRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.exception.ForbiddenException;
import com.example.bankcards.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class BankTransatcionService {

    private final CardService cardService;

    @Transactional
    public TransactionBankAnswer transferMoney(TransactionBankRequest request, UserDetails userDetails) {
        CustomUserDetails user =  (CustomUserDetails) userDetails;
        CardAnswerDto from = cardService.getCard(request.getFromCardId());
        CardAnswerDto to = cardService.getCard(request.getToCardId());

        String forbiddenCardId = getForbiddenCard(to, from, user.getId());
        if (Strings.isNotBlank(forbiddenCardId)) {
            throw new ForbiddenException(MessageFormat.format("The card {0} does not belong to the user {1}",
                    from.getId(), user.getId()));
        }

        CardAnswerDto fromCardDto = cardService.minusMoney(from.getId(), request.getAmount());
        CardAnswerDto toCardDto = cardService.plusMoney(to.getId(), request.getAmount());

        return TransactionBankAnswer.builder()
                .toCard(toCardDto)
                .fromCard(fromCardDto)
                .timestamp(LocalDateTime.now())
                .errorMessage(null)
                .build();
    }

    private String getForbiddenCard(CardAnswerDto to, CardAnswerDto from, UUID userId) {
        if (!userId.equals(from.getUserId())) {
            return from.getUserId().toString();
        }
        if (!userId.equals(to.getUserId())) {
            return to.getUserId().toString();
        }
        return Strings.EMPTY;
    }
}
