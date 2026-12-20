package com.panut.centralbanking.transactionservice.application.transactions.clearing.implement;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabaseIdFlag;
import com.panut.centralbanking.transactionservice.api.service.account.data.BalanceChangeData;
import com.panut.centralbanking.transactionservice.api.service.account.data.related.BalanceChangeType;
import com.panut.centralbanking.transactionservice.application.property.TransactionClearingProperty;
import com.panut.centralbanking.transactionservice.application.transactions.clearing.service.BalanceChangeEventClearingQueryService;
import com.panut.centralbanking.transactionservice.application.transactions.clearing.service.TransactionClearingService;
import com.panut.centralbanking.transactionservice.core.BalanceChangeEventStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class TransactionClearingServiceImpl implements TransactionClearingService {
    private final BalanceChangeEventClearingQueryService query;
    private final TransactionClearingProperty property;


    public TransactionClearingServiceImpl(BalanceChangeEventClearingQueryService query,
                                          TransactionClearingProperty property) {
        this.query = query;
        this.property = property;
    }

    @Override
    public Flux<BalanceChangeData> getBulkPending() {
        return query.getBulk(BalanceChangeEventStatus.PENDING,
                property.getSizeLimit(),
                property.getNewBlacklistExpiry(),
                BalanceChangeType.getBalanceTypes());
    }

    @Override
    public Flux<BalanceChangeData> getBulkPendingOverdraft() {
        return query.getBulk(BalanceChangeEventStatus.PENDING,
                property.getSizeLimit(),
                property.getNewBlacklistExpiry(),
                BalanceChangeType.getOverdraftTypes());
    }

}
