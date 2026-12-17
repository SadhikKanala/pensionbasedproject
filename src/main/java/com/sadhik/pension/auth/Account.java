package com.sadhik.pension.auth;

import jakarta.persistence.*;

@Entity
@Table(name = "app_accounts")
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;
    @Column(nullable = false, unique = true, length = 254)
    private String email;
    @Column(nullable = false)
    private String passwordHash;

    protected Account() {}

    public Account(String fullName, String email, String passwordHash) {
        this.fullName = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    String getPasswordHash() { return passwordHash; }
}
