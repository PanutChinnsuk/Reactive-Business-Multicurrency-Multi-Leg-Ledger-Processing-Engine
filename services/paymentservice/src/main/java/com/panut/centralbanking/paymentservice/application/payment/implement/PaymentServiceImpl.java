package com.panut.centralbanking.paymentservice.application.payment.implement;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appsecuritycore.usersecurity.UserSecurityContexts;
import com.panut.centralbanking.paymentservice.api.request.PaymentRequest;
import com.panut.centralbanking.paymentservice.api.response.PaymentResponse;
import com.panut.centralbanking.paymentservice.api.service.accountservice.AccountServiceController;
import com.panut.centralbanking.paymentservice.api.service.accountservice.request.GetAccountIdFromNumbersRequest;
import com.panut.centralbanking.paymentservice.api.service.accountservice.request.GetAccountIdWithOwnershipRequest;
import com.panut.centralbanking.paymentservice.application.payment.service.PaymentEventService;
import com.panut.centralbanking.paymentservice.application.payment.service.PaymentService;
import com.panut.centralbanking.paymentservice.core.TopicType;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.Set;

@Service
public class PaymentServiceImpl implements PaymentService {
    private final AccountServiceController accountServiceController;
    private final PaymentEventService paymentEventService;

    public PaymentServiceImpl(AccountServiceController accountServiceController,
                              PaymentEventService paymentEventService) {
        this.accountServiceController = accountServiceController;
        this.paymentEventService = paymentEventService;
    }

    @Override
    public Mono<CommonResult<PaymentResponse>> payment(final PaymentRequest r,
                                                       final TopicType topicType) {
        return UserSecurityContexts.getCurrentUser()
                .flatMap(user -> {
                    var currentCustomerId = user.getCustomerId();

                    var getWithOwnershipRequest =
                            new GetAccountIdWithOwnershipRequest(
                                    r.getMyAccountNumber(),
                                    currentCustomerId);
                    var getWithNumbersRequest =
                            new GetAccountIdFromNumbersRequest(
                                    Set.of(r.getTargetAccountNumber())
                            );

                    return accountServiceController.getAccountIdsFromNumbers(
                            getWithNumbersRequest, getWithOwnershipRequest);
                })
                .flatMap(map -> {
                    var fromAccountId = map.get(r.getMyAccountNumber());
                    var targetAccountId = map.get(r.getTargetAccountNumber());

                    // safe guard,
                    // account service already guaranteed that this map must exist for
                    // both or does not
                    Objects.requireNonNull(fromAccountId);
                    Objects.requireNonNull(targetAccountId);

                    return paymentEventService.issue(fromAccountId, targetAccountId,
                            r.getAmount(), topicType);
                })
                .thenReturn(PaymentResponse.fromRequest(r))
                .map(response -> new CommonResult<>(response));
    }
}
