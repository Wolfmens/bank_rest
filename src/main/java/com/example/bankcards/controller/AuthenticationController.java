package com.example.bankcards.controller;

import com.example.bankcards.dto.answer.AuthResponseDto;
import com.example.bankcards.dto.request.LoginUserDto;
import com.example.bankcards.service.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    @Operation(
            summary = "Аутентификация пользователя"
    )
    @PostMapping("/signin")
    public AuthResponseDto authenticationUser(@Valid @RequestBody LoginUserDto request) {
        return authenticationService.authUser(request);
    }
}
