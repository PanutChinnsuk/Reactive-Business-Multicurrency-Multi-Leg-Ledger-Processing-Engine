package com.panut.centralbanking.paymentservice.api.service.accountservice.wrapper;


import com.panut.centralbanking.paymentservice.api.service.accountservice.request.GetAccountIdFromNumbersRequest;
import com.panut.centralbanking.paymentservice.api.service.accountservice.request.GetAccountIdWithOwnershipRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class GetAccountIdsFromNumbersRequestsWrapper {
    private GetAccountIdFromNumbersRequest getAccountIdFromNumbersRequest;
    private GetAccountIdWithOwnershipRequest getAccountIdWithOwnershipRequest;
}
