package com.panut.centralbanking.paymentservice.cleanup;

import com.panut.centralbanking.paymentservice.testrepository.PaymentEventTestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RepositoryCleanup {
    @Autowired
    private PaymentEventTestRepository paymentEventTestRepository;



    public void hardCleanup() {
        paymentEventTestRepository.deleteAll().block();
    }
}
