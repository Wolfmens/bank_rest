package com.example.bankcards.controller;

import com.example.bankcards.dto.answer.UserDtoAnswer;
import com.example.bankcards.dto.request.UserDtoRequest;
import com.example.bankcards.entity.Role;
import com.example.bankcards.security.JwtUtils;
import com.example.bankcards.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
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

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserService userService;

    private static List<UserDtoAnswer> users;

    @TestConfiguration
    static class TestConfig {

        @Bean
        public UserService userService() {
            return Mockito.mock(UserService.class);
        }


        @Bean
        public JwtUtils objectMapper() {
            return Mockito.mock(JwtUtils.class);
        }

        @Bean
        public UserDetailsService userDetailsService() {
            return Mockito.mock(UserDetailsService.class);
        }
    }

    @BeforeAll
    public static void setup() {
        UserDtoAnswer userFirst = UserDtoAnswer.builder()
                .id(UUID.randomUUID())
                .username("Григорий")
                .email("grisha@example.com")
                .password("strongPassword222")
                .build();

        UserDtoAnswer userTwo = UserDtoAnswer.builder()
                .id(UUID.randomUUID())
                .username("Ольга")
                .email("olga@example.com")
                .password("strongPassword111")
                .build();

        users = List.of(userFirst, userTwo);

    }

    @Test
    void createUser_shouldReturn200_whenValidRequest() throws Exception {
        UserDtoRequest request = UserDtoRequest.builder()
                .username("Григорий")
                .email("grisha@example.com")
                .password("securePassword123")
                .roles(Set.of(Role.ROLE_USER))
                .build();

        UserDtoAnswer answer = UserDtoAnswer.builder()
                .id(UUID.randomUUID())
                .username("Григорий")
                .email("grisha@example.com")
                .password("strongPassword456")
                .build();

        when(userService.registrUser(request)).thenReturn(answer);

        String actualResponse =
                mockMvc.perform(post("/user/create")
                                .with(jwt()
                                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                        .jwt(jwt -> jwt.subject("admin")))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        String expectedResponse = objectMapper.writeValueAsString(answer);

        Mockito.verify(userService, Mockito.times(1)).registrUser(request);

        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void getUsers_shouldReturnListUSers_WhenValidRequest() throws Exception {
        when(userService.findAll(1, 10)).thenReturn(users);

        String actualResponse =
                mockMvc.perform(get("/user")
                                .queryParam("pageNumber", String.valueOf(1))
                                .queryParam("pageSize", String.valueOf(10))
                                .with(jwt()
                                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                        .jwt(jwt -> jwt.subject("admin")))
                        )
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        String expectedResponse = objectMapper.writeValueAsString(users);

        Mockito.verify(userService, Mockito.times(1)).findAll(1, 10);

        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void getUserById_shouldReturnUser_WhenValidRequest() throws Exception {
        UserDtoAnswer answer = UserDtoAnswer.builder()
                .id(UUID.randomUUID())
                .username("Григорий")
                .email("grisha@example.com")
                .password("strongPassword456")
                .build();

        when(userService.getUserById(answer.getId())).thenReturn(answer);

        String actualResponse =
                mockMvc.perform(get("/user/{id}", answer.getId())
                                .with(jwt()
                                        .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                        .jwt(jwt -> jwt.subject("admin")))
                        )
                        .andExpect(status().isOk())
                        .andReturn()
                        .getResponse()
                        .getContentAsString();

        String expectedResponse = objectMapper.writeValueAsString(answer);

        Mockito.verify(userService, Mockito.times(1)).getUserById(answer.getId());

        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void blockUser_shouldReturn200_WhenValidIdUser() throws  Exception {
        doNothing().when(userService).blockUSer(any(UUID.class));

        int status = mockMvc.perform(put("/user/blocking/{id}", UUID.randomUUID())
                        .with(jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))
                                .jwt(jwt -> jwt.subject("admin")))
                )
                .andExpect(status().isOk())
                .andReturn()
                .getResponse().getStatus();

        Mockito.verify(userService, Mockito.times(1)).blockUSer(any(UUID.class));

        assertEquals(status, HttpStatus.OK.value());
    }
}