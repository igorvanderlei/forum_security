package br.edu.ufape.seginf.forum.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String privateKeyPath,
        String certificatePath,
        long expirationMinutes,
        long refreshExpirationDays
) {
}
