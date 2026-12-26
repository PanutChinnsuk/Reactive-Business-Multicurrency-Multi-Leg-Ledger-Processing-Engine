package com.panut.centralbanking.paymentservice.application.payment.validator;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.paymentservice.api.request.PaymentRequest;
import com.panut.centralbanking.paymentservice.api.service.accountservice.response.AccountPaymentResponse;


public class PaymentRequestValidator {



    public static void validatePaymentRequestWithAccountPaymentResponse(
            final PaymentRequest paymentRequest,
            final AccountPaymentResponse response) {

        if (paymentRequest.getAmount().compareTo(response.getAvailableBalance()) < 0)
            throw new BusinessException("Insufficient balance to make a payment.");
    }
}
