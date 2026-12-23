package com.panut.centralbanking.transactionservice.application.kafkalistener.paymentservice;


import com.panut.centralbanking.appcore.kafka.topics.KafkaWorkerConstant;
import com.panut.centralbanking.appcore.kafka.topics.SharedKafkaTopics;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.appsecuritycore.operationsecurity.aspect.annotations.parameteridentity.OperationKeyRequest;
import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.application.idempotency.IdempotencyService;
import com.panut.centralbanking.transactionservice.application.kafkalistener.paymentservice.data.PaymentEvent;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.CommonTransactionService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.FxToFxTransactionService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.FxTransactionService;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.OverdraftTransactionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.DltStrategy;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@Transactional(propagation = Propagation.REQUIRES_NEW)
public class PaymentEventListenerHandler {
    private final IdempotencyService idempotencyService;
    private final FxToFxTransactionService fxToFxTransactionService;
    private final FxTransactionService fxTransactionService;
    private final OverdraftTransactionService overdraftTransactionService;
    private final CommonTransactionService commonTransactionService;

    public PaymentEventListenerHandler(IdempotencyService idempotencyService,
                                       FxToFxTransactionService fxToFxTransactionService,
                                       FxTransactionService fxTransactionService,
                                       OverdraftTransactionService overdraftTransactionService,
                                       CommonTransactionService commonTransactionService) {
        this.idempotencyService = idempotencyService;
        this.fxToFxTransactionService = fxToFxTransactionService;
        this.fxTransactionService = fxTransactionService;
        this.overdraftTransactionService = overdraftTransactionService;
        this.commonTransactionService = commonTransactionService;
    }

    private static final String listenOn = SharedKafkaTopics.PAYMENT_EVENTS
            + KafkaWorkerConstant.DEFAULT;


    @RetryableTopic(
            dltStrategy = DltStrategy.FAIL_ON_ERROR
    )
    @KafkaListener(
            containerFactory = "paymentEventListener",
            topics = listenOn
    )
    public void orchest(PaymentEvent paymentEvent) {

        var stream = defaultMethod(paymentEvent);
        stream.subscribe();
    }

    public Mono<Void> defaultMethod(final PaymentEvent paymentEvent) {
        return Mono.just(paymentEvent)
                .flatMap(event -> {
                    var topicType = event.getTopicType();
                    var request = AbsoluteTransferRequest.fromPaymentEvent(event);
                    var idempotency = new OperationSecurityRequest(null);
                    idempotency.setIdempotencyKey(event.getId());

                    return switch (topicType) {
                        case BASE_TO_FOREIGN -> fxTransactionService
                                .baseBuyForeign(request, idempotency);
                        case FOREIGN_TO_BASE -> fxTransactionService
                                .foreignBuyBase(request, idempotency);
                        case FOREIGN_TO_FOREIGN -> fxToFxTransactionService
                                .foreignToForeign(request, idempotency);
                        case SAME_CURRENCY_TRANSFER -> commonTransactionService
                                .sameCurrencyTransfer(request, idempotency);
                        case SAME_CURRENCY_EXPENSE -> commonTransactionService
                                .sameCurrencyExpense(request, idempotency);
                        case SAME_CURRENCY_ASSET -> commonTransactionService
                                .sameCurrencyAsset(request, idempotency);

                        case null, default -> Mono.empty();
                    };
                }).then();
    }
}
