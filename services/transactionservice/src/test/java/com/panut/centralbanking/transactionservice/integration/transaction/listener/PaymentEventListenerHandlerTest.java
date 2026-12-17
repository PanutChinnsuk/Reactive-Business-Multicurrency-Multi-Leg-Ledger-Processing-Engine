package com.panut.centralbanking.transactionservice.integration.transaction.listener;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appcore.kafka.topics.KafkaWorker;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.request.GetAccountsInfoForTransactionRequest;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateGetLatestRequest;
import com.panut.centralbanking.transactionservice.application.idempotency.IdempotencyService;
import com.panut.centralbanking.transactionservice.application.kafkalistener.paymentservice.PaymentEventListenerHandler;
import com.panut.centralbanking.transactionservice.application.kafkalistener.paymentservice.data.PaymentEvent;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.TransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.PipelineTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.implement.CommonTransactionServiceImpl;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.CommonTransactionService;
import com.panut.centralbanking.transactionservice.core.TransactionType;
import com.panut.centralbanking.transactionservice.core.kafkaprocessor.TopicType;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.DataBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

import static org.mockito.Mockito.*;


public class PaymentEventListenerHandlerTest implements IntegrationDevTest {
    @Autowired
    private PaymentEventListenerHandler paymentEventListener;

    @Autowired
    private IdempotencyService idempotencyService;

    @MockitoSpyBean
    private CommonTransactionServiceImpl commonTransactionService;

    @MockitoSpyBean
    private AccountServiceController accountServiceController;

    @MockitoSpyBean
    private TransferPipeline transferPipeline;



    private PaymentEvent paymentEvent() {
        return new PaymentEvent(UUID.randomUUID().toString(),
                SeededDatabase.ID_NORMAL_ACCOUNT_1,
                SeededDatabase.ID_NORMAL_ACCOUNT_2,
                BigDecimal.ONE,
                TopicType.SAME_CURRENCY_ASSET,
                KafkaWorker.DEFAULT,
                LocalDateTime.now());
    }


    @Test
    public void shouldCalledWithBlock() {
        var event = paymentEvent();

        try {paymentEventListener.defaultMethod(event).block();}catch (Exception e) {};


        verify(commonTransactionService)
                .sameCurrencyAsset(any(AbsoluteTransferRequest.class),
                        any(OperationSecurityRequest.class));
    }

    @Test
    public void shouldCalled() {
        var event = paymentEvent();
        var accountsInfo = Mono.just(DataBuilder.validAccountsInfo(Collections.emptySet(),
                event.getPrincipalAccountId(), event.getTargetAccountId()));

        doReturn(accountsInfo)
                .when(accountServiceController)
                        .getAccountsInfoForTransaction(any(
                                GetAccountsInfoForTransactionRequest.class
                        ));

        StepVerifier.create(paymentEventListener.defaultMethod(event))
                .verifyComplete();
    }


    @Test
    public void shouldNotProcess() {
        var event = paymentEvent();

        idempotencyService.setIdempotency(event.getId(),
                event).block();

        try {paymentEventListener.defaultMethod(event).block();}catch (Exception e) {};

        verify(transferPipeline, times(0))
                .transfer(any(PipelineTransferData.class));

    }
}
