package com.sadhik.pension.auth;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.Locale;
import com.sadhik.pension.exception.ConflictException;
import com.sadhik.pension.model.Member;
import com.sadhik.pension.repository.MemberRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {
    private final AccountRepository accounts;
    private final PasswordEncoder encoder;
    private final MemberRepository members;
    private final Clock clock;

    public AccountService(AccountRepository accounts, PasswordEncoder encoder,
                          MemberRepository members, Clock clock) {
        this.accounts = accounts;
        this.encoder = encoder;
        this.members = members;
        this.clock = clock;
    }

    @Transactional
    public AccountView register(RegisterRequest input) {
        String email = normalize(input.email());
        if (accounts.existsByEmail(email)) {
            throw new ConflictException("This email is already registered. Sign in instead.");
        }
        if (input.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Use a password of at most 72 UTF-8 bytes.");
        }
        Account account = accounts.saveAndFlush(new Account(
            input.fullName().strip(), email, encoder.encode(input.password())));
        seedPracticeMembers(account);
        return AccountView.from(account);
    }

    // Derive ownership from Spring Security, never from a client-supplied owner ID.
    public Account current() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return accounts.findByEmail(email).orElseThrow();
    }

    static String normalize(String email) { return email.strip().toLowerCase(Locale.ROOT); }

    private void seedPracticeMembers(Account owner) {
        LocalDate today = LocalDate.now(clock);
        members.save(new Member(owner, "sadhik kanala", today.minusYears(64), 30, new BigDecimal("60000")));
        members.save(new Member(owner, "basha", today.minusYears(45), 15, new BigDecimal("45000")));
        members.save(new Member(owner, "Meera", today.minusYears(62), 25, new BigDecimal("52000")));
    }
}
