package com.panut.centralbanking.transactionservice.integration.transaction.instructionbased;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.request.GetAccountsInfoForTransactionRequest;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.application.calculations.cuts.CutCalculator;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.InternalTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.InternalLinearTransferPipelineData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.TransferCutPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.enums.TransferCutPolicyEnum;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1.data.CustomAccountTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import com.panut.centralbanking.transactionservice.core.TransactionLineDirection;
import com.panut.centralbanking.transactionservice.integration.transaction.cleanrepo.RepositoryCleanUp;
import com.panut.centralbanking.transactionservice.integration.transaction.utils.DataBuilder;
import com.panut.centralbanking.transactionservice.testrepository.TransactionLineTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionMultiFxContentTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionMultiFxDirectionContentTestRepository;
import com.panut.centralbanking.transactionservice.testrepository.TransactionProfileTestRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.panut.centralbanking.transactionservice.integration.transaction.utils.CustomAccountTransferDataBuilder.customAccountTransferData;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CutProcessingTest implements IntegrationDevTest {
    @Autowired
    private InternalTransferPipeline internalTransferPipeline;

    @Autowired
    private RepositoryCleanUp cleanRepo;

    @MockitoSpyBean
    private AccountServiceController accountServiceController;

    @MockitoSpyBean
    private FxRateServiceController fxRateServiceController;

    @Autowired
    private TransactionLineTestRepository transactionLineTestRepository;

    @Autowired
    private TransactionProfileTestRepository profileTestRepository;

    @Autowired
    private TransactionMultiFxContentTestRepository fxContentTestRepository;

    @Autowired
    private TransactionMultiFxDirectionContentTestRepository directionContentTestRepository;

    private String account1 = DataBuilder.account1;
    private String account2 = DataBuilder.account2;
    private String internal1 = DataBuilder.internalAccount1;
    private BigDecimal amount = BigDecimal.valueOf(29152.2456);
    private BigDecimal cutPercent = BigDecimal.valueOf(0.1914);

    private List<String> transactionIds = new ArrayList<>();

    private ParameterizedTypeReference<Map<String, AccountData>> accountDataMapType =
            new ParameterizedTypeReference<Map<String, AccountData>>() {};

    private GetAccountsInfoForTransactionResponse accountsInfo() {
        return DataBuilder.validAccountsInfo(Set.of(internal1),
                account1, account2, internal1);
    }

    private void returnAccountsInfo(GetAccountsInfoForTransactionResponse accountsInfo) {
        doReturn(Mono.just(accountsInfo))
                .when(accountServiceController)
                .getAccountsInfoForTransaction(any(GetAccountsInfoForTransactionRequest.class));
    }

    private List<TransferCutPolicy> cutPolicies(BigDecimal percent,
                                                TransferCutPolicyEnum transferCutPolicyEnum) {
        return List.of(
                new TransferCutPolicy(account2, internal1,
                        percent,
                        transferCutPolicyEnum)
                        .order(0)
        );
    }

    private InternalLinearTransferPipelineData nonNestedCut(List<TransferCutPolicy> cutPolicies) {
        List<CustomAccountTransferData> transferData = List.of(
                customAccountTransferData(account1, amount, TransactionLineDirection.DEBIT,
                        account1),
                customAccountTransferData(account2, amount, TransactionLineDirection.CREDIT,
                        account2),
                customAccountTransferData(internal1, BigDecimal.ZERO, TransactionLineDirection.CREDIT,
                        internal1)
        );


        return new InternalLinearTransferPipelineData(transferData, null,
                null, null, cutPolicies);
    }



    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanUp(transactionIds);
    }


    @Test
    public void shouldCutPostProcessing() {
        commonCut(cutPolicies(cutPercent, TransferCutPolicyEnum.AFTER_PROCESSING));
    }

    @Test
    public void shouldCutPreProcessing() {
        commonCut(cutPolicies(cutPercent, TransferCutPolicyEnum.BEFORE_PROCESSING));
    }

    private void commonCut(List<TransferCutPolicy> cutPolicies) {
        var accountsInfo = accountsInfo();
        returnAccountsInfo(accountsInfo);

        var data = nonNestedCut(cutPolicies);

        var result = internalTransferPipeline.customLinearTransfer(data).block();
        transactionIds.add(result.getTransactionId());

        BigDecimal cut = CutCalculator.cut(amount, cutPercent,
                CurrencyCode.getBaseCurrency());


        var lines = transactionLineTestRepository.findByTransactionId(result.getTransactionId())
                .collectMap(a -> a.getAccountId()).block();

        var toLine = lines.get(internal1);
        Assertions.assertEquals(cut.setScale(SeededDatabase.DATABASE_DECIMAL_DIGITS),
                toLine.getConvertedAmount());

    }

}
