package com.panut.centralbanking.transactionservice.integration.audit;

import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.application.audit.AuditService;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import com.panut.centralbanking.transactionservice.application.audit.aspect.handler.AuditAspect;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.TransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.implement.CommonTransactionServiceImpl;
import com.panut.centralbanking.transactionservice.infrastructure.model.audit.Audit;
import com.panut.centralbanking.transactionservice.infrastructure.repository.AuditRepository;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.AccountControllerDataBuilder;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.DataBuilder;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransferAuditTest implements IntegrationDevTest {


    @Autowired
    private CommonTransactionServiceImpl commonTransactionService;

    @MockitoSpyBean
    private TransferPipeline transferPipeline;

    @MockitoSpyBean
    private AuditAspect auditAspect;

    @MockitoSpyBean
    private AuditService auditService;

    @MockitoSpyBean
    private AccountServiceController accountServiceController;

    @MockitoSpyBean
    private AuditRepository auditRepository;


    private String account1 = DataBuilder.account1;
    private String account2 = DataBuilder.account2;

    @Test
    public void shouldAudit() throws Throwable {
        AccountControllerDataBuilder.controllerReturn(
                DataBuilder.validAccountsInfo(Collections.emptySet(),
                        account1, account2), accountServiceController);

        var op = new OperationSecurityRequest("a");
        op.setIdempotencyKey(UUID.randomUUID().toString());


        StepVerifier.create(commonTransactionService.sameCurrencyTransfer(
                new AbsoluteTransferRequest(
                        account1, account2,
                        BigDecimal.TEN),
                op
        )).expectNextCount(1)
                .verifyComplete();

        verify(auditAspect)
                .auditAspect(any(ProceedingJoinPoint.class),
                        any(AuditOperation.class));
        verify(auditService)
                .audit(anyString());
        verify(auditRepository)
                .save(any(Audit.class));


    }

}
