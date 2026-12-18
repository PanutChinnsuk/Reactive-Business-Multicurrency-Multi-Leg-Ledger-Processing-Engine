package com.panut.centralbanking.paymentservice.application.payment.service;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.paymentservice.api.request.PaymentRequest;
import com.panut.centralbanking.paymentservice.api.response.PaymentResponse;
import com.panut.centralbanking.paymentservice.core.TopicType;
import reactor.core.publisher.Mono;

public interface PaymentService {
    Mono<CommonResult<PaymentResponse>> payment(PaymentRequest r,
                                                TopicType topicType);
}
