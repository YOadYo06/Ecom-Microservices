package com.YOadYo.user.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthData {
    private String refreshToken;
    private String accessToken;
    private String tokenType;
    private long expiresIn;
}
