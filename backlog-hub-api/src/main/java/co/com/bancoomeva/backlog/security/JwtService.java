
package co.com.bancoomeva.backlog.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;

@Service
public class JwtService {

    private final SecretKey secretKey;

    public JwtService(
            @Value("${app.jwt.secret}") String jwtSecret
    ) {

        byte[] keyBytes;

        try {
            keyBytes = Base64.getDecoder().decode(jwtSecret);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                "APP_JWT_SECRET debe estar codificada en Base64",
                ex
            );
        }

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                "La clave JWT debe tener al menos 256 bits"
            );
        }

        this.secretKey = new SecretKeySpec(
            keyBytes,
            "HmacSHA256"
        );
    }

    public SecretKey getSecretKey() {
        return secretKey;
    }

    public String generarToken(
            String username,
            List<String> roles
    ) {

        Instant ahora = Instant.now();

        return Jwts.builder()
            .subject(username)
            .claim("username", username)
            .claim("authorities", roles)
            .issuedAt(Date.from(ahora))
            .expiration(
                Date.from(
                    ahora.plus(1, ChronoUnit.HOURS)
                )
            )
            .signWith(secretKey)
            .compact();
    }
}
