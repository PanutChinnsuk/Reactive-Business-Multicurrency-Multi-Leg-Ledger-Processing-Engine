package com.panut.centralbanking.securitygatewayservice.api.service.customer.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GetCustomerIdFromUserIdRequest {
    @NotBlank
    private String userId;
}
