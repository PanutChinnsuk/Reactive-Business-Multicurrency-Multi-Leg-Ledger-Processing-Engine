package com.panut.centralbanking.accountservice.api.request.wrapper;

import com.panut.centralbanking.accountservice.api.request.GetAccountIdWithOwnershipRequest;
import com.panut.centralbanking.accountservice.api.request.serviceonly.GetAccountIdFromNumbersRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class GetAccountIdsFromNumbersRequestsWrapper {
    @NotNull
    @Valid
    private GetAccountIdFromNumbersRequest getAccountIdFromNumbersRequest;

    @NotNull
    @Valid
    private GetAccountIdWithOwnershipRequest getAccountIdWithOwnershipRequest;
}
