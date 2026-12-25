package com.panut.centralbanking.transactionservice.application.transactions.transaction.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.user.InternalLinearTransferRequest;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.InternalTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.InternalLinearTransferPipelineData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.InternalLinearTransactionService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransactionServiceWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
@Transactional(propagation = Propagation.REQUIRED)
public class InternalLinearTransactionServiceImpl implements InternalLinearTransactionService {
    private final InternalTransferPipeline internalTransferPipeline;
    private final TransactionServiceWrapper transactionServiceWrapper;

    public InternalLinearTransactionServiceImpl(InternalTransferPipeline internalTransferPipeline,
                                                TransactionServiceWrapper transactionServiceWrapper) {
        this.internalTransferPipeline = internalTransferPipeline;
        this.transactionServiceWrapper = transactionServiceWrapper;
    }


    @Override
    @AuditOperation("internalLinear")
    public Mono<CommonResult<TransactionCreationPipelineResult>>
    linear(final InternalLinearTransferRequest r,
           final OperationSecurityRequest securityRequest) {
        return transactionServiceWrapper.answer(
                internalTransferPipeline::customLinearTransfer,
                new InternalLinearTransferPipelineData(r.getCustomData(),
                        r.getTransferPolicies(),
                        r.getLedgerPolicies(),
                        r.getCurrencyPairs(),
                        r.getCutPolicies()),
                securityRequest,
                TransactionCreationPipelineResult.class
        );
    }
}
