package com.panut.centralbanking.accountservice.api.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class GetAccountIdWithOwnershipRequest {
    @NotBlank
    private String accountNumber;

    @NotBlank
    private String principalCustomerId;
}
