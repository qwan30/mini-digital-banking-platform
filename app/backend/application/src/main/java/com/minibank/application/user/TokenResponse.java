package com.minibank.application.user;

/**
 * Public token response returned by successful authentication.
 *
 * @param accessToken signed JWT access token
 * @param tokenType token type, always {@code Bearer}
 * @param expiresIn token lifetime in seconds
 * @param refreshToken opaque refresh token for session rotation
 */
public record TokenResponse(String accessToken, String tokenType, long expiresIn, String refreshToken) {
}
