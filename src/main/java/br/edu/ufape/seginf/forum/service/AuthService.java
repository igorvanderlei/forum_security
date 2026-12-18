package br.edu.ufape.seginf.forum.service;

import br.edu.ufape.seginf.forum.config.JwtProperties;
import br.edu.ufape.seginf.forum.dto.LoginRequest;
import br.edu.ufape.seginf.forum.dto.RefreshTokenRequest;
import br.edu.ufape.seginf.forum.dto.RegisterRequest;
import br.edu.ufape.seginf.forum.dto.TokenResponse;
import br.edu.ufape.seginf.forum.model.RefreshToken;
import br.edu.ufape.seginf.forum.model.User;
import br.edu.ufape.seginf.forum.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties jwtProperties;

    @Transactional
    public TokenResponse register(RegisterRequest request) throws Exception {

        User user = userService.register(request);

        return issueTokens(user);
    }

    @Transactional
    public TokenResponse login(LoginRequest request) throws Exception {

        User user = userService.findByUsername(request.username());

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {
            throw new BadCredentialsException("Credenciais inválidas");
        }

        return issueTokens(user);
    }

    @Transactional
    public TokenResponse refresh(RefreshTokenRequest request) throws Exception {

        String tokenHash = sha256(request.refreshToken());

        RefreshToken refreshToken =
                refreshTokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new BadCredentialsException(
                                        "Refresh token inválido"
                                )
                        );

        if (refreshToken.getRevokedAt() != null) {
            throw new BadCredentialsException("Refresh token revogado");
        }

        if (refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expirado");
        }

        refreshToken.setRevokedAt(Instant.now());

        return issueTokens(refreshToken.getUser());
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {

        String tokenHash = sha256(request.refreshToken());

        refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(token -> {
                    token.setRevokedAt(Instant.now());
                    refreshTokenRepository.save(token);
                });
    }

    private TokenResponse issueTokens(User user) throws Exception {

        String accessToken = jwtService.generateAccessToken(user);

        String refreshTokenValue = generateRefreshTokenValue();

        RefreshToken refreshToken = RefreshToken.builder()
                .tokenHash(sha256(refreshTokenValue))
                .user(user)
                .createdAt(Instant.now())
                .expiresAt(
                        Instant.now().plusSeconds(
                                jwtProperties.refreshExpirationDays()
                                        * 24 * 60 * 60
                        )
                )
                .build();

        refreshTokenRepository.save(refreshToken);

        return new TokenResponse(accessToken, refreshTokenValue);
    }

    private String generateRefreshTokenValue() {

        byte[] randomBytes = new byte[32];

        new SecureRandom().nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    private String sha256(String value) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Erro ao calcular hash do refresh token",
                    e
            );
        }
    }
}
