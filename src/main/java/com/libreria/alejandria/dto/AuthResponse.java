package com.libreria.alejandria.dto;

public record AuthResponse(String token, String type, long expiresInMs) {
    public AuthResponse(String token, long expiresInMs) {
        this(token, "Bearer", expiresInMs);
    }
}