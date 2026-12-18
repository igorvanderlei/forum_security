package br.edu.ufape.seginf.forum.security;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

public final class CertificateUtil {

    private CertificateUtil() {
    }

    public static X509Certificate readX509Certificate(String path)
            throws Exception {

        CertificateFactory factory =
                CertificateFactory.getInstance("X.509");

        try (InputStream inputStream = Files.newInputStream(Path.of(path))) {
            return (X509Certificate)
                    factory.generateCertificate(inputStream);
        }
    }

    public static PublicKey extractValidPublicKey(
            X509Certificate certificate
    ) throws Exception {

        certificate.checkValidity();
        return certificate.getPublicKey();
    }

    public static PrivateKey readPrivateKeyPKCS8(String path)
            throws Exception {

        String privateKeyPem = Files.readString(Path.of(path))
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s", "");

        byte[] privateKeyDer =
                Base64.getDecoder().decode(privateKeyPem);

        PKCS8EncodedKeySpec keySpec =
                new PKCS8EncodedKeySpec(privateKeyDer);

        KeyFactory keyFactory = KeyFactory.getInstance("RSA");

        return keyFactory.generatePrivate(keySpec);
    }
}
