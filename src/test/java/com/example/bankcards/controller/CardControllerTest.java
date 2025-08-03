package com.example.bankcards.controller;

import com.example.bankcards.dto.answer.CardAnswerDto;
import com.example.bankcards.dto.answer.CardBalanceAnswerDto;
import com.example.bankcards.dto.request.CardRequestDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.enums.StatusCard;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.security.JwtUtils;
import com.example.bankcards.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.RandomUtils;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CardController.class)
@AutoConfigureMockMvc
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CardService cardService;

    @TestConfiguration
    static class TestConfig {

        @Bean
        public CardService cardService() {
            return Mockito.mock(CardService.class);
        }

        @Bean
        public JwtUtils jwtUtils() {
            return Mockito.mock(JwtUtils.class);
        }

        @Bean
        public UserDetailsService userDetailsService() {
            return Mockito.mock(UserDetailsService.class);
        }
    }

    @Test
    void getCards_shouldReturnListCard_whenRequestByUser() throws Exception {
        User user = User.builder()
                .id(UUID.randomUUID())
                .roles(Set.of(Role.ROLE_USER))
                .email("some@some.ru")
                .isBlocked(false)
                .username("someName")
                .password("111133334444")
                .build();

        CardAnswerDto answer = CardAnswerDto.builder()
                .id(UUID.randomUUID())
                .maskCard("someMask")
                .userId(user.getId())
                .status(StatusCard.EXPIRED.name())
                .balance(BigDecimal.ZERO)
                .validityYear("20")
                .validityMonth("05")
                .build();


        CustomUserDetails customUserDetails = new CustomUserDetails(user);

        when(cardService.getAllCards(1, 10, customUserDetails)).thenReturn(List.of(answer));

        String actualResponse =
                mockMvc.perform(get("/card")
                                .queryParam("pageNumber", String.valueOf(1))
                                .queryParam("pageSize", String.valueOf(10))
                                .with(user(customUserDetails))
                        )
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        String expectedResponse = objectMapper.writeValueAsString(List.of(answer));

        Mockito.verify(cardService, Mockito.times(1)).getAllCards(1, 10, customUserDetails);

        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void getCardById_shouldReturnUser_WhenValidRequest() throws Exception {
        UUID id = UUID.randomUUID();

        CardAnswerDto answer = CardAnswerDto.builder()
                .id(UUID.randomUUID())
                .maskCard("someMask")
                .userId(id)
                .status(StatusCard.EXPIRED.name())
                .balance(BigDecimal.ZERO)
                .validityYear("20")
                .validityMonth("05")
                .build();

        User user = User.builder()
                .id(UUID.randomUUID())
                .roles(Set.of(Role.ROLE_USER))
                .email("some@some.ru")
                .isBlocked(false)
                .username("someName")
                .password("111133334444")
                .build();
        CustomUserDetails customUserDetails = new CustomUserDetails(user);

        when(cardService.getCard(id)).thenReturn(answer);

        String actualResponse =
                mockMvc.perform(get("/card/{id}", id)
                                .with(user(customUserDetails))
                        )
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        String expectedResponse = objectMapper.writeValueAsString(answer);

        Mockito.verify(cardService, Mockito.times(1)).getCard(id);

        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void createCard_shouldReturn200_whenValidRequest() throws Exception {
        UUID userId = UUID.randomUUID();

        CardRequestDto requestDto = CardRequestDto.builder()
                .cardNumber("1234567891234345")
                .userId(UUID.randomUUID())
                .build();

        CardAnswerDto answer = CardAnswerDto.builder()
                .id(UUID.randomUUID())
                .maskCard("someMask")
                .userId(userId)
                .status(StatusCard.EXPIRED.name())
                .balance(BigDecimal.ZERO)
                .validityYear("20")
                .validityMonth("05")
                .build();

        when(cardService.createCard(requestDto)).thenReturn(answer);

        String actualResponse =
                mockMvc.perform(post("/card/create")
                                .with(jwt()
                                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                        .jwt(jwt -> jwt.subject("admin")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestDto)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();


        String expectedResponse = objectMapper.writeValueAsString(answer);

        Mockito.verify(cardService, Mockito.times(1)).createCard(requestDto);

        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void activateCard() throws Exception {
        doNothing().when(cardService).activateCard(any(UUID.class));

        int status = mockMvc.perform(put("/card/activate/{id}", UUID.randomUUID())
                        .with(jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .jwt(jwt -> jwt.subject("admin")))
                )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse().getStatus();

        Mockito.verify(cardService, Mockito.times(1)).activateCard(any(UUID.class));

        assertEquals(status, HttpStatus.OK.value());

    }

    @Test
    void blockingCard() throws Exception {
        doNothing().when(cardService).blockingCard(any(UUID.class));

        int status = mockMvc.perform(put("/card/blocking/{id}", UUID.randomUUID())
                        .with(jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .jwt(jwt -> jwt.subject("admin")))
                )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse().getStatus();

        Mockito.verify(cardService, Mockito.times(1)).blockingCard(any(UUID.class));

        assertEquals(status, HttpStatus.OK.value());
    }

    @Test
    void deleteCard() throws Exception {
        doNothing().when(cardService).deleteCard(any(UUID.class));

        int status = mockMvc.perform(delete("/card/delete/{id}", UUID.randomUUID())
                        .with(jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .jwt(jwt -> jwt.subject("admin")))
                )
                .andExpect(status().isNoContent())
                .andReturn()
                .getResponse().getStatus();

        Mockito.verify(cardService, Mockito.times(1)).deleteCard(any(UUID.class));

        assertEquals(status, HttpStatus.NO_CONTENT.value());
    }

    @Test
    void getBalance() throws Exception {
        UUID cardId = UUID.randomUUID();

        CardBalanceAnswerDto cardBalanceAnswerDto =
                CardBalanceAnswerDto.builder()
                        .id(cardId)
                        .cardNumber("someCardNumber")
                        .balance(BigDecimal.valueOf(RandomUtils.nextInt(0, 100)))
                        .build();

        User user = User.builder()
                .id(UUID.randomUUID())
                .roles(Set.of(Role.ROLE_USER))
                .email("some@some.ru")
                .isBlocked(false)
                .username("someName")
                .password("111133334444")
                .build();

        CustomUserDetails customUserDetails = new CustomUserDetails(user);

        when(cardService.getBalanceCard(cardId)).thenReturn(cardBalanceAnswerDto);

        String response = mockMvc.perform(get("/card/balance/{id}", cardId)
                        .with(user(customUserDetails)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Mockito.verify(cardService, Mockito.times(1)).getBalanceCard(cardId);
        String expectedResponse = objectMapper.writeValueAsString(cardBalanceAnswerDto);

        assertEquals(expectedResponse, response);
    }

    @Test
    void requestBlockingCard() throws Exception {
        UUID cardId = UUID.randomUUID();

        when(cardService.requestBlockingCard(cardId)).thenReturn("Success");
        User user = User.builder()
                .id(UUID.randomUUID())
                .roles(Set.of(Role.ROLE_USER))
                .email("some@some.ru")
                .isBlocked(false)
                .username("someName")
                .password("111133334444")
                .build();

        CustomUserDetails customUserDetails = new CustomUserDetails(user);

        String response = mockMvc.perform(get("/card/request/blocking/{id}", cardId)
                        .with(user(customUserDetails)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Mockito.verify(cardService, Mockito.times(1)).requestBlockingCard(cardId);

        String expectedResponse = "Success";

        assertEquals(expectedResponse, response);
    }
}