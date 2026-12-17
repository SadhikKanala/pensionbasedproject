package com.sadhik.pension.auth;

// Return an explicit DTO to keep credentials out of HTTP responses.
public record AccountView(String fullName, String email) {
    static AccountView from(Account a) { return new AccountView(a.getFullName(), a.getEmail()); }
}
