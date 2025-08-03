package com.example.bankcards.security.configuration;

import com.example.bankcards.security.JwtAuthenticationEntryPoint;
import com.example.bankcards.security.JwtFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final UserDetailsService userDetailsService;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtFilter jwtFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());

        return daoAuthenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authorizeRequests -> {
                            authorizeRequests.requestMatchers(HttpMethod.POST, "/card/create/*").hasRole("ADMIN")
                                    .requestMatchers(HttpMethod.PUT, "/card/activate/*").hasRole("ADMIN")
                                    .requestMatchers(HttpMethod.DELETE, "/card/delete/*").hasRole("ADMIN")
                                    .requestMatchers(HttpMethod.PUT, "/card/blocking/*").hasRole("ADMIN")
                                    .requestMatchers(HttpMethod.PUT, "/card/balance/*").hasRole("USER")
                                    .requestMatchers(HttpMethod.GET, "/card").hasAnyRole("ADMIN", "USER")
                                    .requestMatchers("/user/**").hasRole("ADMIN")
                                    .requestMatchers(HttpMethod.GET, "/card/request/blocking/").hasRole("USER")
                                    .requestMatchers(HttpMethod.POST, "/bank/transaction").hasRole("USER")
                                    .requestMatchers(HttpMethod.POST, "/auth/signin").permitAll()
                                    .requestMatchers(HttpMethod.GET, "/swagger-ui/**",
                                            "/v3/api-docs/**",
                                            "/swagger-resources/**",
                                            "/webjars/**").permitAll()
                                    .anyRequest().authenticated();
                        }

                )
                .exceptionHandling(exception -> exception.authenticationEntryPoint(authenticationEntryPoint))
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(configurer -> configurer.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
