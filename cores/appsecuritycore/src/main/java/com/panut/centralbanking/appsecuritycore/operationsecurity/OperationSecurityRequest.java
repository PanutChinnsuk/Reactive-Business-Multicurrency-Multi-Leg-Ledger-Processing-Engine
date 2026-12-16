package com.panut.centralbanking.appsecuritycore.operationsecurity;

import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;


public class OperationSecurityRequest {
    private String operationKey;
    private String idempotencyKey;

    public OperationSecurityRequest(String operationKey) {
        this.operationKey = operationKey;
    }

    public OperationSecurityRequest() {
    }


    public String getOperationKey() {
        return operationKey;
    }

    public void setOperationKey(String operationKey) {
        this.operationKey = operationKey;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        if (this.idempotencyKey != null)
            throw new SystemMisused("OperationSecurityRequest idempotency key can only " +
                    "be set once.");

        this.idempotencyKey = idempotencyKey;
    }
}
