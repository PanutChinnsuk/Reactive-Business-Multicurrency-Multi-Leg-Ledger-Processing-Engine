package com.panut.centralbanking.accountservice.api.request.serviceonly;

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
    @NotNull
    @NotEmpty
    private Set<String> accountNumbers;
}
