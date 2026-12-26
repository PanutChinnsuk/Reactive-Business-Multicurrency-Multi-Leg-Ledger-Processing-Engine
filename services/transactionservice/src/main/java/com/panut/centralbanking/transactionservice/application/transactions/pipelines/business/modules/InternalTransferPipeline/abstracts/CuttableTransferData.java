package com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.abstracts;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1.data.CustomAccountTransferData;

import java.math.BigDecimal;

public interface CuttableTransferData<T> {
    public String getObjectIdentity();
    public String getAccountId();
    public BigDecimal getAmountToCut();
    public CuttableTransferData acceptCut(BigDecimal amount);
    public CuttableTransferData cut(BigDecimal amount);
}
