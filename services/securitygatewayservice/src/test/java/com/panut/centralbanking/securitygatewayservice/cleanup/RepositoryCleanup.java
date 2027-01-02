package com.panut.centralbanking.securitygatewayservice.cleanup;

import com.panut.centralbanking.securitygatewayservice.testrepository.AccessSessionTestRepository;
import com.panut.centralbanking.securitygatewayservice.testrepository.RefreshSessionTestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class RepositoryCleanup {
    @Autowired
    private AccessSessionTestRepository testRepository;

    @Autowired
    private RefreshSessionTestRepository refreshTestRepository;


    public void hardCleanUp(String... userIds) {
        Arrays.stream(userIds).forEach(id -> {
            refreshTestRepository.deleteByUserId(id).block();
            testRepository.deleteByUserId(id).block();
        });
    }
}
