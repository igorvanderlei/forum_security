package br.edu.ufape.seginf.forum.dto;

public record TokenResponse(
        String tokenType,
        String accessToken,
        String refreshToken
) {
    public TokenResponse(String accessToken, String refreshToken) {
        this("Bearer", accessToken, refreshToken);
    }
}
