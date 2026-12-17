package com.sadhik.pension.auth;

import jakarta.servlet.DispatcherType;

import org.springframework.boot.autoconfigure.security.servlet.PathRequest;
// import org.springframework.boot.autoconfigure.security.reactive.PathRequest;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(12); }

    @Bean
    UserDetailsService users(AccountRepository accounts) {
        return email -> {
            Account account = accounts.findByEmail(AccountService.normalize(email))
                .orElseThrow(() -> new UsernameNotFoundException("Unknown account"));
            return User.withUsername(account.getEmail())
                .password(account.getPasswordHash()).roles("USER").build();
        };
    }

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        // Default session-based CSRF protection stays enabled, including for login.
        http.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/h2-console***").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                .anyRequest().authenticated())
            .requestCache(cache -> cache.disable())
            .exceptionHandling(errors -> errors.authenticationEntryPoint(
                (req, res, ex) -> res.setStatus(401)))
            .formLogin(login -> login
                .loginProcessingUrl("/api/auth/login")
                .usernameParameter("email")
                .successHandler((req, res, auth) -> res.setStatus(204))
                .failureHandler((req, res, ex) -> res.setStatus(401)))
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .deleteCookies("JSESSIONID")
                .logoutSuccessHandler((req, res, auth) -> res.setStatus(204)));
        return http.build();
    }
    @Bean
@Order(1)
SecurityFilterChain h2ConsoleSecurity(HttpSecurity http)
        throws Exception {

    return http
        .securityMatcher(PathRequest.toH2Console())
        .authorizeHttpRequests(auth ->
            auth.anyRequest().permitAll())
        .csrf(csrf -> csrf.disable())
        .headers(h ->
            h.frameOptions(f -> f.sameOrigin()))
        .build();
}
}
