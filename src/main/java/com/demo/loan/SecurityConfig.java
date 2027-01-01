package com.demo.loan;

import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
public class SecurityConfig {
    // CSRF tokens are off: the session cookie is SameSite=Lax and no cross-origin access is allowed.
    @Bean
    SecurityFilterChain chain(HttpSecurity http) throws Exception {
        return http.csrf(c -> c.disable())
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                        .requestMatchers("/api/loans/summary", "/actuator/prometheus").hasRole("OFFICER")
                        .requestMatchers(HttpMethod.PATCH, "/api/loans/*").hasRole("OFFICER")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    CommandLineRunner officerAccount(AccountRepository accounts, PasswordEncoder encoder,
            @Value("${app.officer.email}") String email, @Value("${app.officer.password}") String password) {
        return args -> {
            String id = email.trim().toLowerCase(Locale.ROOT);
            if (!id.isEmpty() && !password.isEmpty() && accounts.findByEmail(id).isEmpty())
                accounts.save(new Account(id, "Loan officer", encoder.encode(password), true));
        };
    }
}
