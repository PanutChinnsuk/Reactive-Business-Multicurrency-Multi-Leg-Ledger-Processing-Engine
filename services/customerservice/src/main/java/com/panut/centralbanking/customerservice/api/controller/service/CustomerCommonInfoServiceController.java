package com.panut.centralbanking.customerservice.api.controller.service;

import com.panut.centralbanking.appcore.servicemaps.InternalServiceMapping;
import com.panut.centralbanking.appcore.servicemaps.map.CustomerService;
import com.panut.centralbanking.appsecuritycore.servicesecurity.aspect.annotations.ServiceHasAuthorityExpectsMono;
import com.panut.centralbanking.customerservice.api.request.GetCustomerIdFromUserIdRequest;
import com.panut.centralbanking.customerservice.api.request.GetUserIdFromCustomerIdRequest;
import com.panut.centralbanking.customerservice.application.customer.query.CustomerQuery;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(InternalServiceMapping.API)
public class CustomerCommonInfoServiceController {
    private final CustomerQuery customerQuery;

    public CustomerCommonInfoServiceController(CustomerQuery customerQuery) {
        this.customerQuery = customerQuery;
    }


    @PostMapping(CustomerService.GET_USER_ID_FROM_CUSTOMER_ID_METHOD)
    @ServiceHasAuthorityExpectsMono(CustomerService.GET_USER_ID_FROM_CUSTOMER_ID_METHOD)
    public Mono<String> getUserIdFromCustomerId(
            @RequestBody @Valid GetUserIdFromCustomerIdRequest r) {
        return customerQuery.findUserIdFromCustomerId(r.getCustomerId());
    }


    @PostMapping(CustomerService.GET_CUSTOMER_ID_FROM_USER_ID_METHOD)
    @ServiceHasAuthorityExpectsMono(CustomerService.GET_CUSTOMER_ID_FROM_USER_ID_METHOD)
    public Mono<String> getCustomerIdFromUserId(
            @RequestBody @Valid GetCustomerIdFromUserIdRequest r) {
        return customerQuery.findCustomerIdFromUserId(r.getUserId());
    }


}
