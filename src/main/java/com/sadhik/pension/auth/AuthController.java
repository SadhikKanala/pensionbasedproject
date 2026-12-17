package com.sadhik.pension.auth;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AccountService service;

    public AuthController(AccountService service) { this.service = service; }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) { return token; }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AccountView register(@Valid @RequestBody RegisterRequest registration) {
        return service.register(registration);
    }

    @GetMapping("/me")
    public AccountView me() { return AccountView.from(service.current()); }

    // Login and logout are processed in the security filter chain.
}
