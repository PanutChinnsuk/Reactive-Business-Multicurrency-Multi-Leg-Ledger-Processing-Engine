package com.panut.centralbanking.paymentservice.api.controller;


import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.paymentservice.api.request.PaymentRequest;
import com.panut.centralbanking.paymentservice.api.response.PaymentResponse;
import com.panut.centralbanking.paymentservice.application.payment.service.PaymentService;
import com.panut.centralbanking.paymentservice.core.TopicType;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasAuthority('USER')")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }


    @PostMapping("/same-currency")
    public Mono<ResponseEntity<CommonResult<PaymentResponse>>> sameCurrency(
            @RequestBody @Valid PaymentRequest r) {
        return paymentService.payment(r, TopicType.SAME_CURRENCY_TRANSFER)
                .map(result ->
                        new ResponseEntity<>(result, HttpStatus.OK));
    }

}
