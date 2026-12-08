package com.smoothiegin.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "smoothiegin.security")
public class JwtProperties {

    /**
     * HMAC secret for signing JWTs. Override with {@code SMOOTHIEGIN_JWT_SECRET}.
     * Must be at least 32 characters.
     */
    private String jwtSecret = "dev-only-smoothiegin-jwt-secret-change-me";

    /** Token lifetime in milliseconds (default 7 days). */
    private long jwtExpirationMs = 7L * 24 * 60 * 60 * 1000;

    public String getJwtSecret() {
        return jwtSecret;
    }

    public void setJwtSecret(String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public long getJwtExpirationMs() {
        return jwtExpirationMs;
    }

    public void setJwtExpirationMs(long jwtExpirationMs) {
        this.jwtExpirationMs = jwtExpirationMs;
    }
}
