package com.panut.centralbanking.transactionservice.integration.audit;

import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.application.audit.AuditService;
import com.panut.centralbanking.transactionservice.infrastructure.model.audit.Audit;
import com.panut.centralbanking.transactionservice.infrastructure.repository.AuditRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.test.StepVerifier;


import static org.mockito.Mockito.*;

public class AuditPersistTest implements IntegrationDevTest {
    @MockitoSpyBean
    private AuditService auditService;


    @MockitoSpyBean
    private AuditRepository auditRepository;


    @Test
    public void shouldPersist() {
        Audit audit = auditService.auditObject("op", "user");

        doReturn(audit)
                .when(auditService)
                .auditObject(anyString(), anyString());


        StepVerifier.create(auditService.audit("op"))
                .verifyComplete();

        //auditService.audit("op").block();


        verify(auditRepository)
                .save(any(Audit.class));
    }
}
