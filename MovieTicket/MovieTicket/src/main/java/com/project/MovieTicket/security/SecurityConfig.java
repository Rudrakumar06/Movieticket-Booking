package com.project.MovieTicket.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/movies", "/shows")
                        .hasAnyRole("BUYER", "MANAGER" , "ADMIN")
                        .requestMatchers(HttpMethod.GET,  "/movies/**"  , "/shows/**", "/bookings", "/bookings/**")
                        .hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/movies", "/movies/**", "/shows", "/shows/**")
                        .hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/movies", "/movies/**", "/shows", "/shows/**")
                        .hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/movies", "/movies/**", "/shows", "/shows/**")
                        .hasAnyRole("MANAGER", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/bookings", "/bookings/**")
                        .hasAnyRole("MANAGER", "BUYER", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/bookings", "/bookings/**")
                        .hasAnyRole("MANAGER", "BUYER", "ADMIN")
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
