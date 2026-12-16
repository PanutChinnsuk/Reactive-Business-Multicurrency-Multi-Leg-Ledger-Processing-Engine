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
import com.panut.centralbanking.transactionservice.infrastructure.model.TransactionLine;
import com.panut.centralbanking.transactionservice.integration.transaction.cleanrepo.RepositoryCleanUp;
import com.panut.centralbanking.transactionservice.testrepository.TransactionLineTestRepository;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.AccountControllerDataBuilder;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.DataBuilder;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Function;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TransactionCommonTransferServiceTest implements IntegrationDevTest {
    @Autowired
    private CommonTransactionServiceImpl commonTransactionService;

    @MockitoSpyBean
    private AccountServiceController accountServiceController;

    @Autowired
    private TransactionLineTestRepository transactionLineTestRepository;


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



    private void test(
            BiFunction<AbsoluteTransferRequest, OperationSecurityRequest,
                                Mono<CommonResult<TransactionCreationPipelineResult>>> f,
            AbsoluteTransferRequest r,
            OperationSecurityRequest sr) {


        TransactionCreationPipelineResult result = f.apply(r, sr).block()
                .getOptionalBody();

        List<TransactionLine> afterResult = transactionLineTestRepository
                .findByTransactionId(result.getTransactionId()).collectList()
                .block();

        Assertions.assertEquals(2, afterResult.size());
        TransactionLine first = afterResult.getFirst();
        TransactionLine last = afterResult.getLast();

        Assertions.assertEquals(first.getBasedAmount(), first.getConvertedAmount());
        Assertions.assertEquals(last.getBasedAmount(), last.getConvertedAmount());


        transactionIds.add(result.getTransactionId());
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
    public void shouldAllowedSameCurrencyTransfer() {
        accountServiceControllerReturnValid();
        test(commonTransactionService::sameCurrencyTransfer,
                absoluteTransferRequest(),
                operationSecurityRequest());
    }

    @Test
    public void shouldAllowedSameCurrencyExpense() {
        accountServiceControllerReturnValid();
        test(commonTransactionService::sameCurrencyExpense,
                absoluteTransferRequest(),
                operationSecurityRequest());
    }

    @Test
    public void shouldAllowedSameCurrencyAsset() {
        accountServiceControllerReturnValid();
        test(commonTransactionService::sameCurrencyAsset,
                absoluteTransferRequest(),
                operationSecurityRequest());
    }

    @Test
    public void shouldNotAllowNonActiveAccounts() {
        AccountControllerDataBuilder.controllerReturn(
                DataBuilder.terminatedAccountsInfo(), accountServiceController);

        Assertions.assertThrows(BusinessException.class,
                () -> test(commonTransactionService::sameCurrencyTransfer,
                        absoluteTransferRequest(),
                        operationSecurityRequest()));
    }

    @Test
    public void shouldNotAllowDifferentCurrency() {
        AccountControllerDataBuilder.controllerReturn(
                DataBuilder.differentCurrencyAccountsInfo(), accountServiceController);

        Assertions.assertThrows(BusinessException.class,
                () -> test(commonTransactionService::sameCurrencyTransfer,
                        absoluteTransferRequest(),
                        operationSecurityRequest()));
    }

}
