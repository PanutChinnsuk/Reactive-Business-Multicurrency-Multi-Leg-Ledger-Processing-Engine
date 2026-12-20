package com.panut.centralbanking.accountservice.api.request.useronly;

import com.panut.centralbanking.accountservice.api.data.AccountOverdraftCreateData;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class AuthorizedAccountOverdraftIssueRequest {
    @NotNull
    @Valid
    private AccountOverdraftCreateData accountOverdraftCreateData;
}
