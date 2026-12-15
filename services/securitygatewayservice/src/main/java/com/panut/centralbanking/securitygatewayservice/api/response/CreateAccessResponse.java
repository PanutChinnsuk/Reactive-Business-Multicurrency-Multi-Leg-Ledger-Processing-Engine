package com.panut.centralbanking.securitygatewayservice.api.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class CreateAccessResponse {
    private String jwtToken;
}
