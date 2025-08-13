package com.santosh.dto;

public class AuthDTO {

    private String email;
    private String password;
    private String token;

    // No-args constructor
    public AuthDTO() {}

    // All-args constructor
    public AuthDTO(String email, String password, String token) {
        this.email = email;
        this.password = password;
        this.token = token;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getToken() {
        return token;
    }
    public void setToken(String token) {
        this.token = token;
    }

    // Manual builder implementation
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String email;
        private String password;
        private String token;

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public AuthDTO build() {
            return new AuthDTO(email, password, token);
        }
    }
}
