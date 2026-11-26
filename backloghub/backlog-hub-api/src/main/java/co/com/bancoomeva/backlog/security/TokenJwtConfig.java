package co.com.bancoomeva.backlog.security;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Jwts;

public final class TokenJwtConfig {

    private TokenJwtConfig() {
    }

    public static final String PREFIX_TOKEN = "Bearer ";

    public static final String HEADER_AUTHORIZATION =
        "Authorization";

    public static final long TOKEN_EXPIRATION =
        60 * 60 * 1000L;
}