package com.example.bankcards.controller;

import com.example.bankcards.dto.answer.CardAnswerDto;
import com.example.bankcards.dto.answer.CardBalanceAnswerDto;
import com.example.bankcards.dto.request.CardRequestDto;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/card")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @Operation(
            summary = "Получение всех карт",
            parameters = {
                    @Parameter(
                            name = "pageSize",
                            in = ParameterIn.HEADER
                    ),
                    @Parameter(
                            name = "pageNumber",
                            in = ParameterIn.HEADER
                    )
            }
    )
    @GetMapping
    public List<CardAnswerDto> getCards(@RequestParam @NotNull Integer pageSize,
                                        @RequestParam @NotNull Integer pageNumber,
                                        @AuthenticationPrincipal UserDetails userDetails) {
        return cardService.getAllCards(pageNumber, pageSize, userDetails);
    }

    @GetMapping("/{id}")
    public CardAnswerDto getCardById(@PathVariable(value = "id") UUID id) {

        return cardService.getCard(id);
    }

    @PostMapping("/create")
    public CardAnswerDto createCard(@Valid @RequestBody CardRequestDto request) {
        return cardService.createCard(request);
    }

    @PutMapping("/activate/{id}")
    public ResponseEntity<Void> activateCard(@PathVariable(value = "id") UUID id) {
        cardService.activateCard(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/blocking/{id}")
    public ResponseEntity<Void> blockingCard(@PathVariable(value = "id") UUID id) {
        cardService.blockingCard(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteCard(@PathVariable(value = "id") UUID id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/balance/{id}")
    public CardBalanceAnswerDto getBalance(@PathVariable(value = "id") UUID id) {
        return cardService.getBalanceCard(id);
    }

    @GetMapping("/request/blocking/{id}")
    public ResponseEntity<String> requestBlockingCard(@PathVariable(value = "id") UUID id) {

        return ResponseEntity.ok(cardService.requestBlockingCard(id));
    }
}
