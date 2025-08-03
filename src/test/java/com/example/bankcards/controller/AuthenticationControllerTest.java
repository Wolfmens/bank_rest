package com.example.bankcards.controller;

import com.example.bankcards.dto.answer.AuthResponseDto;
import com.example.bankcards.dto.request.LoginUserDto;
import com.example.bankcards.entity.Role;
import com.example.bankcards.security.JwtUtils;
import com.example.bankcards.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthenticationController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthenticationService authenticationService;

    @TestConfiguration
    static class AuthenticationControllerTestContext {

        @Bean
        public AuthenticationService authenticationService(){
            return Mockito.mock(AuthenticationService.class);
        }

        @Bean
        public UserDetailsService userDetailsService(){
            return Mockito.mock(UserDetailsService.class);
        }

        @Bean
        public JwtUtils jwtUtils() {
            return Mockito.mock(JwtUtils.class);
        }

    }

    @Test
    void authenticationUser() throws Exception{
        AuthResponseDto answer = AuthResponseDto.builder()
                .id(UUID.randomUUID())
                .username("test")
                .token("test-token")
                .email("someEmail")
                .roles(List.of(Role.ROLE_USER.name()))
                .build();

        LoginUserDto loginUserDto = LoginUserDto.builder()
                .password("1234566666666")
                .username("test")
                .build();

        when(authenticationService.authUser(loginUserDto)).thenReturn(answer);

        String actualResponse =
                mockMvc.perform(post("/auth/signin")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginUserDto)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        String expectedResponse = objectMapper.writeValueAsString(answer);

        Mockito.verify(authenticationService, Mockito.times(1)).authUser(loginUserDto);

        assertEquals(expectedResponse, actualResponse);
    }
}