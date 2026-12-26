package com.panut.centralbanking.paymentservice.integration;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appsecuritycore.usersecurity.context.UserPrincipal;
import com.panut.centralbanking.paymentservice.IntegrationDevTest;
import com.panut.centralbanking.paymentservice.api.request.PaymentRequest;
import com.panut.centralbanking.paymentservice.api.service.accountservice.AccountServiceController;
import com.panut.centralbanking.paymentservice.api.service.accountservice.request.GetAccountIdFromNumbersRequest;
import com.panut.centralbanking.paymentservice.api.service.accountservice.request.GetAccountIdWithOwnershipRequest;
import com.panut.centralbanking.paymentservice.api.service.accountservice.response.AccountPaymentResponse;
import com.panut.centralbanking.paymentservice.application.payment.implement.PaymentServiceImpl;
import com.panut.centralbanking.paymentservice.application.payment.service.PaymentService;
import com.panut.centralbanking.paymentservice.cleanup.RepositoryCleanup;
import com.panut.centralbanking.paymentservice.core.EventStatus;
import com.panut.centralbanking.paymentservice.core.TopicType;
import com.panut.centralbanking.paymentservice.testrepository.PaymentEventTestRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PaymentServiceTest implements IntegrationDevTest {
    @MockitoSpyBean
    private PaymentServiceImpl paymentService;

    @Autowired
    private RepositoryCleanup cleanRepo;

    @Autowired
    private PaymentEventTestRepository testRepository;

    @MockitoSpyBean
    private AccountServiceController accountServiceController;



    private String accountId1 = SeededDatabase.ID_NORMAL_ACCOUNT_1;
    private String accountId2 = SeededDatabase.ID_NORMAL_ACCOUNT_2;
    private String userId = SeededDatabase.ID_USER_1;
    private String customerId = SeededDatabase.ID_CUSTOMER_1;
    private int digits = SeededDatabase.DATABASE_DECIMAL_DIGITS;
    private BigDecimal amount = BigDecimal.TEN;

    private PaymentRequest paymentRequest() {
        return new PaymentRequest("1", "2",
                amount);
    }

    private void returnUser() {
        doReturn(Mono.just(new UserPrincipal(Collections.emptyList(),
                "username")
                .withUserId(userId)
                .withCustomerId(customerId)))
                .when(paymentService).getUser();
    }

    private void returnPaymentResponse(
            BigDecimal expectedAvailableBalance,
            PaymentRequest request) {
        doReturn(Mono.just(
                new AccountPaymentResponse(Map.of(
                        request.getMyAccountNumber(), accountId1,
                        request.getTargetAccountNumber(), accountId2
                ), expectedAvailableBalance)))
                .when(accountServiceController)
                .getAccountIdsFromNumbers(any(GetAccountIdFromNumbersRequest.class),
                        any(GetAccountIdWithOwnershipRequest.class));
    }

    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanup();
    }

    @Test
    public void shouldOutbox() {
        var request = paymentRequest();

        returnUser();
        returnPaymentResponse(amount, request);



        StepVerifier.create(paymentService
                .payment(request, TopicType.SAME_CURRENCY_ASSET)
                        .flatMap(value -> {
                            var body = value.getOptionalBody();

                            Assertions.assertEquals(request.getAmount(), body.getAmount());
                            Assertions.assertEquals(request.getMyAccountNumber(),
                                    body.getFromAccountNumber());
                            Assertions.assertEquals(request.getTargetAccountNumber(),
                                    body.getToAccountNumber());


                            return testRepository
                                    .findById(body.getIdentifier())
                                    .map(event -> {
                                        Assertions.assertEquals(
                                                EventStatus.PENDING,
                                                event.getEventStatus()
                                        );

                                        return event;
                                    });
                        }))
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    public void shouldFailedDueInsufficientBalance() {
        var request = paymentRequest();

        returnUser();
        returnPaymentResponse(amount.add(amount), request);


        StepVerifier.create(paymentService
                        .payment(request, TopicType.SAME_CURRENCY_ASSET))
                .expectError(BusinessException.class)
                .verify();




    }


}
