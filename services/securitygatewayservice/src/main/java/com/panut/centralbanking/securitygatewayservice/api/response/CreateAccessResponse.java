package com.panut.centralbanking.securitygatewayservice.api.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class CreateAccessResponse {
    private String jwtToken;
    private String refreshToken;

    public CreateAccessResponse(String jwtToken) {
        this.jwtToken = jwtToken;
    }

    public CreateAccessResponse(String jwtToken, String refreshToken) {
        this.jwtToken = jwtToken;
        this.refreshToken = refreshToken;
    }


    public CreateAccessResponse withRefreshToken(final String refreshToken) {
        this.refreshToken = refreshToken;

        return this;
    }
}
