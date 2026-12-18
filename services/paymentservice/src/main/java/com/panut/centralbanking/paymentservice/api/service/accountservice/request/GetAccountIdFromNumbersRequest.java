package com.panut.centralbanking.paymentservice.api.service.accountservice.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GetAccountIdFromNumbersRequest {
    private Set<String> accountNumbers;
}
