package com.example.bankcards.security;

import com.example.bankcards.security.configuration.SecurityTokenProperty;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.SignatureException;
import io.jsonwebtoken.UnsupportedJwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtUtils  {

    private final SecurityTokenProperty securityTokenProperties;

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(securityTokenProperties.getSecret()).parseClaimsJws(token);

            return true;

        } catch (SignatureException ex) {
            log.error("Invalid signature: {}", ex.getMessage());
        } catch (MalformedJwtException ex) {
            log.error("Invalid token: {}", ex.getMessage());
        } catch (ExpiredJwtException ex) {
            log.error("Token is expired: {}", ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            log.error("Token operation is unsupported: {}", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            log.error("Claims string is empty: {}", ex.getMessage());
        }
        return false;

    }

    public String getUserNameFromToken(String token) {
        return Jwts
                .parser()
                .setSigningKey(securityTokenProperties.getSecret())
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    public String generateToken(CustomUserDetails userDetails) {
        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(new Date().getTime() + securityTokenProperties.getExpiration().toMillis()))
                .signWith(SignatureAlgorithm.HS512, securityTokenProperties.getSecret())
                .compact();
    }


}
