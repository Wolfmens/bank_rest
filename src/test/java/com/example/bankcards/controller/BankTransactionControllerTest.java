package com.example.bankcards.controller;

import com.example.bankcards.dto.answer.CardAnswerDto;
import com.example.bankcards.dto.answer.TransactionBankAnswer;
import com.example.bankcards.dto.request.TransactionBankRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.enums.StatusCard;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.security.JwtUtils;
import com.example.bankcards.service.BankTransatcionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BankTransactionController.class)
@AutoConfigureMockMvc
class BankTransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BankTransatcionService bankTransatcionService;

    @TestConfiguration
    static class BankTransactionControllerTestContext {

        @Bean
        public BankTransatcionService bankTransatcionService() {
            return Mockito.mock(BankTransatcionService.class);
        }

        @Bean
        public UserDetailsService userDetailsService() {
            return Mockito.mock(UserDetailsService.class);
        }

        @Bean
        public JwtUtils jwtUtils() {
            return Mockito.mock(JwtUtils.class);
        }
    }

    @Test
    void transferMoney() throws Exception {
        SecurityContextHolder.clearContext();
        UUID fromCardId = UUID.randomUUID();
        UUID toCardId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        TransactionBankRequest request = TransactionBankRequest.builder()
                .fromCardId(fromCardId)
                .toCardId(toCardId)
                .amount(BigDecimal.TEN)
                .build();

        User user = User.builder()
                .id(userId)
                .roles(Set.of(Role.ROLE_USER))
                .email("some@some.ru")
                .isBlocked(false)
                .username("someName")
                .password("111133334444")
                .build();

        CustomUserDetails customUserDetails = new CustomUserDetails(user);

        CardAnswerDto fromCardDto = CardAnswerDto.builder()
                .id(fromCardId)
                .maskCard("someMask1")
                .userId(user.getId())
                .status(StatusCard.ACTIVE.name())
                .balance(BigDecimal.valueOf(490))
                .validityYear("20")
                .validityMonth("05")
                .build();

        CardAnswerDto toCardDto = CardAnswerDto.builder()
                .id(toCardId)
                .maskCard("someMask2")
                .userId(user.getId())
                .status(StatusCard.ACTIVE.name())
                .balance(BigDecimal.valueOf(20))
                .validityYear("20")
                .validityMonth("05")
                .build();

        TransactionBankAnswer bankAnswer = TransactionBankAnswer.builder()
                .errorMessage(null)
                .timestamp(LocalDateTime.now())
                .fromCard(fromCardDto)
                .toCard(toCardDto)
                .success(true)
                .build();

        when(bankTransatcionService.transferMoney(request, customUserDetails)).thenReturn(bankAnswer);

        Authentication auth = new UsernamePasswordAuthenticationToken(
                customUserDetails,
                null,
                customUserDetails.getAuthorities()
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        String actualResponse =
                mockMvc.perform(post("/bank/transaction")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request))
                        )
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        String expectedResponse = objectMapper.writeValueAsString(bankAnswer);

        Mockito.verify(bankTransatcionService, Mockito.times(1)).transferMoney(request, customUserDetails);

        assertEquals(expectedResponse, actualResponse);

    }
}