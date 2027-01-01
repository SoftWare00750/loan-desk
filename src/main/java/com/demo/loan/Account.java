package com.demo.loan;

import jakarta.persistence.*;

@Entity
public class Account {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true, nullable = false) private String email;
    private String name;
    private String passwordHash;
    private boolean officer;

    protected Account() {}

    public Account(String email, String name, String passwordHash, boolean officer) {
        this.email = email;
        this.name = name;
        this.passwordHash = passwordHash;
        this.officer = officer;
    }

    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isOfficer() { return officer; }
}
