package com.panut.centralbanking.transactionservice.application.transactions.transaction.implement.manage;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.api.request.user.manage.TransactionIdRequest;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.TransactionManagePipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.authorization.TransactionAuthorizePipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.cancellation.TransactionCancellationPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.copy.TransactionCopyPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.posting.TransactionPostPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.manage.reverse.TransactionReversePipeline;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransactionManagementService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.TransactionServiceWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Service
@Transactional(propagation = Propagation.REQUIRED)
public class TransactionManagementServiceImpl implements TransactionManagementService {

    private final TransactionAuthorizePipeline authorizationPipeline;
    private final TransactionCancellationPipeline cancellationPipeline;
    private final TransactionCopyPipeline cloningPipeline;
    private final TransactionPostPipeline postingPipeline;
    private final TransactionReversePipeline reversingPipeline;

    private final TransactionServiceWrapper wrapper;

    public TransactionManagementServiceImpl(
            TransactionAuthorizePipeline authorizationPipeline,
            TransactionCancellationPipeline cancellationPipeline,
            TransactionCopyPipeline cloningPipeline,
            TransactionPostPipeline postingPipeline,
            TransactionReversePipeline reversingPipeline,
            TransactionServiceWrapper wrapper) {

        this.authorizationPipeline = authorizationPipeline;
        this.cancellationPipeline = cancellationPipeline;
        this.cloningPipeline = cloningPipeline;
        this.postingPipeline = postingPipeline;
        this.reversingPipeline = reversingPipeline;
        this.wrapper = wrapper;
    }

    @Override
    @AuditOperation("authorize")
    public Mono<CommonResult<TransactionManagePipelineResult>> authorize(
            final TransactionIdRequest r,
            final OperationSecurityRequest securityRequest) {

        return wrapper.answer(
                authorizationPipeline::authorize,
                r.getTransactionId(),
                securityRequest,
                TransactionManagePipelineResult.class);
    }

    @Override
    @AuditOperation("cancel")
    public Mono<CommonResult<TransactionManagePipelineResult>> cancel(
            final TransactionIdRequest r,
            final OperationSecurityRequest securityRequest) {

        return wrapper.answer(
                cancellationPipeline::cancel,
                r.getTransactionId(),
                securityRequest,
                TransactionManagePipelineResult.class);
    }

    @Override
    @AuditOperation("clone")
    public Mono<CommonResult<TransactionCreationPipelineResult>> clone(
            final TransactionIdRequest r,
            final OperationSecurityRequest securityRequest) {

        return wrapper.answer(
                cloningPipeline::copyTransaction,
                r.getTransactionId(),
                securityRequest,
                TransactionCreationPipelineResult.class);
    }

    @Override
    @AuditOperation("post")
    public Mono<CommonResult<TransactionManagePipelineResult>> post(
            final TransactionIdRequest r,
            final OperationSecurityRequest securityRequest) {

        return wrapper.answer(
                postingPipeline::post,
                r.getTransactionId(),
                securityRequest,
                TransactionManagePipelineResult.class);
    }

    @Override
    @AuditOperation("reverse")
    public Mono<CommonResult<TransactionManagePipelineResult>> reverse(
            final TransactionIdRequest r,
            final OperationSecurityRequest securityRequest) {

        return wrapper.answer(
                reversingPipeline::reverse,
                r.getTransactionId(),
                securityRequest,
                TransactionManagePipelineResult.class);
    }
}