package com.demo.loan;

import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    public record Register(@NotBlank @Size(max = 100) String name, @NotBlank @Email String email,
            @NotNull @Size(min = 8, max = 64) String password) {}
    public record Login(@NotBlank String email, @NotBlank @Size(max = 64) String password) {}
    public record Me(String name, String email, boolean officer) {}

    private final AccountRepository accounts;
    private final PasswordEncoder encoder;

    public AuthController(AccountRepository accounts, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @PostMapping("/register")
    public Me register(@Valid @RequestBody Register r, HttpServletRequest req, HttpServletResponse res) {
        String email = r.email().trim().toLowerCase(Locale.ROOT);
        try {
            return signIn(accounts.saveAndFlush(
                    new Account(email, r.name().trim(), encoder.encode(r.password()), false)), req, res);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "That email already has an account. Sign in instead.");
        }
    }

    @PostMapping("/login")
    public Me login(@Valid @RequestBody Login l, HttpServletRequest req, HttpServletResponse res) {
        Account account = accounts.findByEmail(l.email().trim().toLowerCase(Locale.ROOT))
                .filter(a -> encoder.matches(l.password(), a.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong email or password."));
        return signIn(account, req, res);
    }

    @GetMapping("/me")
    public Me me(Authentication auth) { return view(accounts.findByEmail(auth.getName()).orElseThrow()); }

    @PostMapping("/logout")
    public void logout(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
    }

    private Me signIn(Account a, HttpServletRequest req, HttpServletResponse res) {
        if (req.getSession(false) != null) req.changeSessionId();
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(a.getEmail(), null,
                List.of(new SimpleGrantedAuthority(a.isOfficer() ? "ROLE_OFFICER" : "ROLE_CUSTOMER"))));
        SecurityContextHolder.setContext(context);
        new HttpSessionSecurityContextRepository().saveContext(context, req, res);
        return view(a);
    }

    private static Me view(Account a) { return new Me(a.getName(), a.getEmail(), a.isOfficer()); }
}
