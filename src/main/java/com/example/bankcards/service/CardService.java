package com.example.bankcards.service;

import com.example.bankcards.config.CardEncryptProperty;
import com.example.bankcards.dto.answer.CardAnswerDto;
import com.example.bankcards.dto.answer.CardBalanceAnswerDto;
import com.example.bankcards.dto.answer.UserDtoAnswer;
import com.example.bankcards.dto.request.CardRequestDto;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.enums.StatusCard;
import com.example.bankcards.exception.EntityExistException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.util.CardEncrypt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardService {

    private final CardRepository cardRepository;
    private final UserService userService;
    private final CardEncryptProperty  cardEncryptProperty;

    @Transactional(readOnly = true)
    public List<CardAnswerDto> getAllCards(Integer pageNumber, Integer pageSize, UserDetails userDetails) {
        CustomUserDetails customUserDetails = (CustomUserDetails) userDetails;
        List<Card> cardList;
        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize);
        if (isRoleUser(customUserDetails)) {
            cardList = cardRepository.findAllById(customUserDetails.getId(),pageRequest).getContent();
        } else {
            cardList = cardRepository.findAll(pageRequest).getContent();
        }

        return cardList.stream()
                .map(card -> CardAnswerDto.builder()
                        .id(card.getId())
                        .balance(card.getBalance())
                        .maskCard(card.getCardMask())
                        .status(card.getStatus().name())
                        .validityYear(card.getValidityYear())
                        .validityMonth(card.getValidityMonth())
                        .userId(card.getUser().getId())
                        .build())
                .toList();

    }

    private boolean isRoleUser(CustomUserDetails customUserDetails) {
        return customUserDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.contains("ROLE_USER"));
    }

    @Transactional(readOnly = true)
    public CardAnswerDto getCard(UUID id) {
        Card card = cardRepository.findById(id).orElseThrow();

        return CardAnswerDto.builder()
                .id(card.getId())
                .balance(card.getBalance())
                .maskCard(card.getCardMask())
                .status(card.getStatus().name())
                .validityYear(card.getValidityYear())
                .validityMonth(card.getValidityMonth())
                .userId(card.getUser().getId())
                .build();
    }

    @Transactional
    public CardAnswerDto createCard(CardRequestDto request) {
        List<Card> byCardMask = cardRepository.findAllByCardMask(CardEncrypt.maskCard(request.getCardNumber()));
        if (!byCardMask.isEmpty()) {
            for (Card card : byCardMask) {
                String cardNumber = CardEncrypt.decrypt(card.getCardNumber(), cardEncryptProperty.getKey(), cardEncryptProperty.getAlgorithm());
                if (request.getCardNumber().equals(cardNumber)) {
                    CardAnswerDto cardDtoExist = CardAnswerDto.builder()
                            .id(card.getId())
                            .userId(card.getUser().getId())
                            .maskCard(CardEncrypt.maskCard(request.getCardNumber()))
                            .balance(card.getBalance())
                            .validityMonth(card.getValidityMonth())
                            .validityYear(card.getValidityYear())
                            .status(card.getStatus().name())
                            .build();

                    throw new EntityExistException("Card with this number exist", cardDtoExist);
                }
            }
        }
        String year = String.valueOf(
                        LocalDate.now().getYear())
                .substring(2);
        String month = String.valueOf(LocalDate.now().getMonth().getValue()).length() == 1 ?
                "0".concat(String.valueOf(LocalDate.now().getMonth().getValue())) :
                String.valueOf(LocalDate.now().getMonth().getValue());
        User user = userService.getUserEntity(request.getUserId());

        String encryptedNumberCard = CardEncrypt.encrypt(request.getCardNumber(), cardEncryptProperty.getKey(), cardEncryptProperty.getAlgorithm());
        String maskCard = CardEncrypt.maskCard(request.getCardNumber());

        Card card = Card.builder()
                .cardNumber(encryptedNumberCard)
                .createdAt(LocalDateTime.now())
                .cardMask(maskCard)
                .balance(BigDecimal.valueOf(0.0D))
                .updateAt(LocalDateTime.now())
                .status(StatusCard.EXPIRED)
                .validityYear(year)
                .validityMonth(month)
                .user(user)
                .build();

        cardRepository.save(card);

        return CardAnswerDto.builder()
                .id(card.getId())
                .userId(card.getUser().getId())
                .maskCard(maskCard)
                .balance(card.getBalance())
                .validityMonth(month)
                .validityYear(year)
                .status(card.getStatus().name())
                .build();
    }

    @Transactional(readOnly = true)
    public Card getCardEntity(UUID id) {
        return cardRepository.findById(id).orElseThrow();
    }

    @Transactional
    public void activateCard(UUID id) {
        Card cardEntity = getCardEntity(id);
        cardEntity.setStatus(StatusCard.ACTIVE);
    }

    @Transactional
    public void blockingCard(UUID id) {
        Card cardEntity = getCardEntity(id);
        cardEntity.setStatus(StatusCard.BLOCKED);
    }

    @Transactional
    public void deleteCard(UUID id) {
        Card cardEntity = getCardEntity(id);
        cardRepository.delete(cardEntity);
    }

    @Transactional(readOnly = true)
    public CardBalanceAnswerDto getBalanceCard(UUID id) {
        Card cardEntity = getCardEntity(id);

        return CardBalanceAnswerDto.builder()
                .id(cardEntity.getId())
                .balance(cardEntity.getBalance())
                .cardNumber(cardEntity.getCardNumber())
                .build();
    }

    @Transactional
    public String requestBlockingCard(UUID id) {
        Card cardEntity = getCardEntity(id);
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        Random random = new Random();
        if (random.nextBoolean()) {
            blockingCard(cardEntity.getId());
            return "SUCCESS BLOCKING CARD " + cardEntity.getCardNumber();
        }
        return "FAIL BLOCKING CARD " + cardEntity.getCardNumber() + " TRY LATER";
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CardAnswerDto minusMoney(UUID id, BigDecimal amount) {
        Card cardFrom = getCardEntity(id);
        if (checkCardExperation(cardFrom)) {
            throw new RuntimeException(String.format("From card %s have expired period", cardFrom.getCardNumber()));
        }
        BigDecimal currentBalance = cardFrom.getBalance();
        BigDecimal totalBalanceCard = currentBalance.subtract(amount);
        if (totalBalanceCard.doubleValue() < 0) {
            throw new IllegalStateException(String.format("Card number transfer money block. Card %s have not money", cardFrom.getCardNumber()));
        }

        return CardAnswerDto.builder()
                .userId(cardFrom.getUser().getId())
                .balance(totalBalanceCard)
                .maskCard(cardFrom.getCardMask())
                .validityMonth(cardFrom.getValidityMonth())
                .validityYear(cardFrom.getValidityMonth())
                .status(cardFrom.getStatus().name())
                .build();

    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public CardAnswerDto plusMoney(UUID id, BigDecimal amount) {
        Card cardTo = getCardEntity(id);
        if (checkCardExperation(cardTo)) {
            throw new RuntimeException(String.format("From card %s have expired period", cardTo.getCardNumber()));
        }
        BigDecimal currentBalance = cardTo.getBalance();
        BigDecimal totalBalanceCard = currentBalance.add(amount);


        return CardAnswerDto.builder()
                .userId(cardTo.getUser().getId())
                .balance(totalBalanceCard)
                .maskCard(cardTo.getCardMask())
                .validityMonth(cardTo.getValidityMonth())
                .validityYear(cardTo.getValidityMonth())
                .status(cardTo.getStatus().name())
                .build();

    }

    private boolean checkCardExperation(Card cardFrom) {
        LocalDate currentDate = LocalDate.now();
        LocalDate cardDate = currentDate.withMonth(Integer.parseInt(cardFrom.getValidityMonth()))
                .withYear(Integer.parseInt(String.valueOf(currentDate.getYear()).substring(0, 2) + cardFrom.getValidityYear()));

        return currentDate.isAfter(cardDate);
    }

}
