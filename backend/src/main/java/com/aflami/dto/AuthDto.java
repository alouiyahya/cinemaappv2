package com.aflami.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTOs for authentication endpoints (login / register).
 */
public class AuthDto {

    @Data
    @NoArgsConstructor
    public static class LoginRequest {
        private String email;
        private String password;
    }

    @Data
    @NoArgsConstructor
    public static class RegisterRequest {
        private String firstname;
        private String lastname;
        private String email;
        private String password;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AuthResponse {
        private Long id;
        private String firstname;
        private String lastname;
        private String email;
        private String role;
    }
}
