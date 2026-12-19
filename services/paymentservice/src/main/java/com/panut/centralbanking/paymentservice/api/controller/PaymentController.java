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

    private ResponseEntity<CommonResult<PaymentResponse>> wrap(
            final CommonResult<PaymentResponse> any
    ) {
        return new ResponseEntity<>(any, HttpStatus.OK);
    }

    @PostMapping("/same-currency")
    public Mono<ResponseEntity<CommonResult<PaymentResponse>>> sameCurrency(
            @RequestBody @Valid PaymentRequest r) {
        return paymentService.payment(r, TopicType.SAME_CURRENCY_TRANSFER)
                .map(this::wrap);
    }

    @PostMapping("/same-currency-asset")
    public Mono<ResponseEntity<CommonResult<PaymentResponse>>> sameCurrencyAsset(
            @RequestBody @Valid PaymentRequest r) {
        return paymentService.payment(r, TopicType.SAME_CURRENCY_ASSET)
                .map(this::wrap);
    }

    @PostMapping("/same-currency-expense")
    public Mono<ResponseEntity<CommonResult<PaymentResponse>>> sameCurrencyExpense(
            @RequestBody @Valid PaymentRequest r) {
        return paymentService.payment(r, TopicType.SAME_CURRENCY_EXPENSE)
                .map(this::wrap);
    }

    @PostMapping("/foreign-to-foreign")
    public Mono<ResponseEntity<CommonResult<PaymentResponse>>>
    foreignToForeign(
            @RequestBody @Valid PaymentRequest r) {
        return paymentService.payment(r, TopicType.FOREIGN_TO_FOREIGN)
                .map(this::wrap);
    }

    @PostMapping("/foreign-to-base")
    public Mono<ResponseEntity<CommonResult<PaymentResponse>>>
    foreignToBase(
            @RequestBody @Valid PaymentRequest r) {
        return paymentService.payment(r, TopicType.FOREIGN_TO_BASE)
                .map(this::wrap);
    }

    @PostMapping("/base-to-foreign")
    public Mono<ResponseEntity<CommonResult<PaymentResponse>>>
    baseToForeign(
            @RequestBody @Valid PaymentRequest r) {
        return paymentService.payment(r, TopicType.BASE_TO_FOREIGN)
                .map(this::wrap);
    }

}
