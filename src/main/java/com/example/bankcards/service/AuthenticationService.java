package com.example.bankcards.service;

import com.example.bankcards.dto.answer.AuthResponseDto;
import com.example.bankcards.dto.request.LoginUserDto;
import com.example.bankcards.exception.AuthenticationException;
import com.example.bankcards.security.CustomUserDetails;
import com.example.bankcards.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationService {

    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;

    public AuthResponseDto authUser(LoginUserDto loginUserDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                       loginUserDto.getUsername(),
                       loginUserDto.getPassword()
                ));

        SecurityContextHolder.getContext().setAuthentication(authentication);

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        if (userDetails.isBlocked()) {
            throw new AuthenticationException("User has been blocked");
        }

        List<String> userRoles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        String token = jwtUtils.generateToken(userDetails);

        return AuthResponseDto.builder()
                .id(userDetails.getId())
                .roles(userRoles)
                .email(userDetails.getEmail())
                .token(token)
                .username(userDetails.getUsername())
                .build();
    }

    public String encodePassword(String password) {
        return passwordEncoder.encode(password);
    }
}
