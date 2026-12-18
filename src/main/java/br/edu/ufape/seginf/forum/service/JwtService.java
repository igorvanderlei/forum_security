package br.edu.ufape.seginf.forum.service;

import br.edu.ufape.seginf.forum.config.JwtProperties;
import br.edu.ufape.seginf.forum.model.Role;
import br.edu.ufape.seginf.forum.model.User;
import br.edu.ufape.seginf.forum.security.CertificateUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtProperties jwtProperties;

    public String generateAccessToken(User user) throws Exception {

        Instant now = Instant.now();

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::name)
                .toList();

        return Jwts.builder()
                .subject(user.getUsername())
                .claim("uid", user.getId())
                .claim("roles", roles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(
                        now.plusSeconds(
                                jwtProperties.expirationMinutes() * 60
                        )
                ))
                .signWith(getPrivateKey(), Jwts.SIG.RS256)
                .compact();
    }

    public Claims parseAndValidate(String token) throws Exception {

        X509Certificate certificate =
                CertificateUtil.readX509Certificate(
                        jwtProperties.certificatePath()
                );

        PublicKey publicKey =
                CertificateUtil.extractValidPublicKey(certificate);

        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private PrivateKey getPrivateKey() throws Exception {
        return CertificateUtil.readPrivateKeyPKCS8(
                jwtProperties.privateKeyPath()
        );
    }
}
