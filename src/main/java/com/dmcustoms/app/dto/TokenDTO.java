package com.dmcustoms.app.dto;

public record TokenDTO(String accessToken, String accessTokenExpiredAt, String refreshToken, String refreshTokenExpiredAt) {
}
