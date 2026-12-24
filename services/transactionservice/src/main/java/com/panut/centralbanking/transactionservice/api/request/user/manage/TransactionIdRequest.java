package com.panut.centralbanking.transactionservice.api.request.user.manage;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class TransactionIdRequest {
    @NotBlank
    private String transactionId;
}
