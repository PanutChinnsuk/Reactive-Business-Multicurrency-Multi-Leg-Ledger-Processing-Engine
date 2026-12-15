package com.panut.centralbanking.transactionservice.application.kafkalistener.paymentservice;


import com.panut.centralbanking.appcore.kafka.topics.KafkaWorkerConstant;
import com.panut.centralbanking.appcore.kafka.topics.SharedKafkaTopics;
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
import reactor.core.publisher.Mono;

@Slf4j
@Component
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
        return idempotencyService
                .isProcessed(paymentEvent.getId())
                .flatMap(processed -> {
                    if (processed) {
                        log.info("already processed");
                        return Mono.just("Success");
                    }


                    var fromAccountId = paymentEvent.getPrincipalAccountId();
                    var toAccountId = paymentEvent.getTargetAccountId();
                    var amount = paymentEvent.getAmount();

                    var topicType = paymentEvent.getTopicType();
                    var request = new AbsoluteTransferRequest(
                            fromAccountId, toAccountId, amount);

                    return switch (topicType) {
                        case BASE_TO_FOREIGN -> fxTransactionService
                                .baseBuyForeign(request);
                        case FOREIGN_TO_BASE -> fxTransactionService
                                .foreignBuyBase(request);
                        case FOREIGN_TO_FOREIGN -> fxToFxTransactionService
                                .foreignToForeign(request);
                        case SAME_CURRENCY_TRANSFER -> commonTransactionService
                                .sameCurrencyTransfer(request);
                        case SAME_CURRENCY_EXPENSE -> commonTransactionService
                                .sameCurrencyExpense(request);
                        case SAME_CURRENCY_ASSET -> commonTransactionService
                                .sameCurrencyAsset(request);
                        case null, default -> Mono.empty();
                    };
                }).then();
    }
}
