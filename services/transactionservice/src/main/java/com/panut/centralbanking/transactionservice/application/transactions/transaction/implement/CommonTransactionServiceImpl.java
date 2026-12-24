package com.panut.centralbanking.transactionservice.application.transactions.transaction.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import com.panut.centralbanking.transactionservice.application.ledgeraccount.LedgerCode;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.TransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.PipelineTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.CommonTransactionService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransferServiceWrapper;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
@Transactional(propagation = Propagation.REQUIRED)
public class CommonTransactionServiceImpl implements CommonTransactionService {
    private final TransferPipeline transferPipeline;
    private final TransferServiceWrapper transferServiceWrapper;

    public CommonTransactionServiceImpl(TransferPipeline transferPipeline,
                                        TransferServiceWrapper transferServiceWrapper) {
        this.transferPipeline = transferPipeline;
        this.transferServiceWrapper = transferServiceWrapper;

    }


    private PipelineTransferData requestToData(final AbsoluteTransferRequest r) {
        return new PipelineTransferData(r.getPrincipalAccountId(),
                r.getTargetAccountId(), r.getAmount());
    }


    private Mono<CommonResult<TransactionCreationPipelineResult>> answer(
            final AbsoluteTransferRequest r,
            final OperationSecurityRequest securityRequest,
            final LedgerCode ledgerCode,
            final TransactionType transactionType) {
        return transferServiceWrapper
                .answer(transferPipeline::transfer,
                        requestToData(r).withSingleLedgerCode(ledgerCode)
                                .withTransactionType(transactionType),
                        securityRequest);
    }

    @Override
    @AuditOperation("sameCurrencyTransfer")
    public Mono<CommonResult<TransactionCreationPipelineResult>> sameCurrencyTransfer(
            final AbsoluteTransferRequest r,
            final OperationSecurityRequest securityRequest) {
        return answer(r,
                securityRequest,
                LedgerCode.COMMON_TRANSFER,
                TransactionType.TRANSFER);
    }

    @Override
    @AuditOperation("sameCurrencyExpense")
    public Mono<CommonResult<TransactionCreationPipelineResult>> sameCurrencyExpense(final AbsoluteTransferRequest r,
                                                                       final OperationSecurityRequest securityRequest) {
        return answer(r,
                securityRequest,
                LedgerCode.EXPENSE_TRANSFER,
                TransactionType.ASSET_EXPENSE);
    }

    @Override
    @AuditOperation("sameCurrencyAsset")
    public Mono<CommonResult<TransactionCreationPipelineResult>> sameCurrencyAsset(final AbsoluteTransferRequest r,
                                                                     final OperationSecurityRequest securityRequest) {
        return answer(r,
                securityRequest,
                LedgerCode.ASSET_TRANSFER,
                TransactionType.ASSET_EXPENSE);
    }
}
