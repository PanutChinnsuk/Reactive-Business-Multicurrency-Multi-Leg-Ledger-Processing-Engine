package com.panut.centralbanking.customerservice.api.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GetUserIdFromCustomerIdRequest {
    @NotBlank
    private String customerId;
}
