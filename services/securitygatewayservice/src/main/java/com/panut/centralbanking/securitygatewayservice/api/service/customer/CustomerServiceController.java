package com.panut.centralbanking.securitygatewayservice.api.service.customer;

import com.panut.centralbanking.appcore.client.Retrieves;
import com.panut.centralbanking.appcore.exceptions.NotFound;
import com.panut.centralbanking.appcore.servicemaps.map.CustomerService;
import com.panut.centralbanking.securitygatewayservice.api.service.customer.request.GetCustomerIdFromUserIdRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class CustomerServiceController {
    private final WebClient customerServiceWebClient;

    public CustomerServiceController(WebClient customerServiceWebClient) {
        this.customerServiceWebClient = customerServiceWebClient;
    }

    private String LOG_NAME = "customerService ";

    public Mono<String> getCustomerIdFromUserId(final GetCustomerIdFromUserIdRequest r) {
        return Retrieves.doRequest(customerServiceWebClient,
                CustomerService.GET_CUSTOMER_ID_FROM_USER_ID_FULL_PATH,
                r,
                NotFound.class,
                LOG_NAME + "getCustomerIdFromUserId",
                String.class);
    }
}
