package com.example.luggar.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/support/chat").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/user").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/location/my").hasAnyRole("OWNER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/location/**").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/reservation").hasAnyRole("CLIENT", "OWNER")
                        .requestMatchers(HttpMethod.GET, "/api/reservation/my-locations").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PATCH, "/api/reservation/*/check-in",
                                "/api/reservation/*/complete").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/api/reservation/qr/*").hasAnyRole("OWNER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/reservation").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/reservation/location/*").hasAnyRole("OWNER", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/location/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PUT, "/api/location/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.DELETE, "/api/location/**").hasRole("OWNER")
                        .requestMatchers("/api/user/me").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/user", "/api/user/*").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/user/*").hasRole("ADMIN")
                        .anyRequest().authenticated())

                .exceptionHandling(e -> e.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
