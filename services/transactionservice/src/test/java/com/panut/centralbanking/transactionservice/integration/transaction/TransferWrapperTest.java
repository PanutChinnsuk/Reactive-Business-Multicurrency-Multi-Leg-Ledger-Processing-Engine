package com.panut.centralbanking.transactionservice.integration.transaction;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appsecuritycore.operationsecurity.OperationSecurityRequest;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.api.request.AbsoluteTransferRequest;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.TransactionCreationPipelineResult;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.implement.CommonTransactionServiceImpl;
import com.panut.centralbanking.transactionservice.application.transactions.transaction.service.CommonTransactionService;
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionLine;
import com.panut.centralbanking.transactionservice.integration.transaction.cleanrepo.RepositoryCleanUp;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.AccountControllerDataBuilder;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.DataBuilder;
import com.panut.centralbanking.transactionservice.testrepository.TransactionLineTestRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransferWrapperTest implements IntegrationDevTest {
    @Autowired
    private CommonTransactionServiceImpl commonTransactionService;

    @MockitoSpyBean
    private AccountServiceController accountServiceController;


    @Autowired
    private RepositoryCleanUp cleanUpRepo;






    public AbsoluteTransferRequest absoluteTransferRequest() {
        return new AbsoluteTransferRequest(SeededDatabase.ID_NORMAL_ACCOUNT_1,
                SeededDatabase.ID_NORMAL_ACCOUNT_2,
                BigDecimal.ONE);
    }

    private List<String> transactionIds = new ArrayList<>();

    @AfterEach
    public void cleanUp() {
        cleanUpRepo.hardCleanUp(transactionIds);
    }



    private void accountServiceControllerReturnValid() {
        AccountControllerDataBuilder.controllerReturn(
                DataBuilder.validAccountsInfo(), accountServiceController);
    }

    private OperationSecurityRequest operationSecurityRequest() {
        var req = new OperationSecurityRequest();

        req.setIdempotencyKey(UUID.randomUUID().toString());

        return req;
    }

    @Test
    public void shouldResultFromIdempotency() {
        var key = operationSecurityRequest();

        accountServiceControllerReturnValid();
        var first = commonTransactionService
                .sameCurrencyTransfer(absoluteTransferRequest(),
                        key).block();

        transactionIds.add(first.getOptionalBody().getTransactionId());

        var second = commonTransactionService
                .sameCurrencyTransfer(absoluteTransferRequest(),
                        key).block();

        Assertions.assertEquals(first.getOptionalBody().getTransactionId(),
                second.getOptionalBody().getTransactionId());
    }


}
