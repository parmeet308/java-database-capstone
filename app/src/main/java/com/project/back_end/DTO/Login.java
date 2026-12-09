package com.project.back_end.DTO;

import com.fasterxml.jackson.annotation.JsonAlias;

/**
 * Login request body.
 * identifier = email for doctors and patients, username for admins.
 * The frontend sends {"email": ..., "password": ...}; @JsonAlias lets that
 * map onto "identifier" too, so both {"identifier": ...} and {"email": ...} work.
 */
public class Login {

    @JsonAlias({ "email", "username" })
    private String identifier;

    private String password;

    public Login() {
    }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
