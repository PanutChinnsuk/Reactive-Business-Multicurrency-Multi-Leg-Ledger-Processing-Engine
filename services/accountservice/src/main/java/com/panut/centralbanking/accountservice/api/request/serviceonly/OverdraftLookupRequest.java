package com.panut.centralbanking.accountservice.api.request.serviceonly;

import com.panut.centralbanking.appcore.util.ListValues;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OverdraftLookupRequest {
    @NotBlank
    private String currentCustomerId;

    @NotBlank
    private String currentAccountId;
    
    private List<String> overdraftedIds;


    public boolean hasOverdraftedIds() {
        return ListValues.hasValue(overdraftedIds);
    }


}
