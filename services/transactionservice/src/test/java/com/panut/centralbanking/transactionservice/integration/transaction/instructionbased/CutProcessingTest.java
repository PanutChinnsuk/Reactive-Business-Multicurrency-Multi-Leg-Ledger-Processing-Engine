package com.panut.centralbanking.transactionservice.integration.transaction.instructionbased;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appcurrencycore.CurrencyCode;
import com.panut.centralbanking.transactionservice.IntegrationDevTest;
import com.panut.centralbanking.transactionservice.api.service.account.AccountServiceController;
import com.panut.centralbanking.transactionservice.api.service.account.request.GetAccountsInfoForTransactionRequest;
import com.panut.centralbanking.transactionservice.api.service.account.response.GetAccountsInfoForTransactionResponse;
import com.panut.centralbanking.transactionservice.api.service.fxRate.FxRateServiceController;
import com.panut.centralbanking.transactionservice.api.service.fxRate.request.FxRateMultiGetLatestRequest;
import com.panut.centralbanking.transactionservice.application.calculations.cuts.CutCalculator;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.InternalTransferPipeline;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.data.InternalLinearTransferPipelineData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.TransferCutPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.cut.enums.TransferCutPolicyLayer;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.ledger.CustomTransferLedgerPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.ledger.enums.TransferLedgerPolicyEnum;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.instructions.layers.processing.truthsource.CustomPerAccountFxTransferDataPolicy;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1.data.CustomAccountTransferData;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.business.modules.InternalTransferPipeline.v1.data.context.CustomAccountTransferDataFxContext;
import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register.data.pre.AccountData;
import com.panut.centralbanking.transactionservice.core.FxDirection;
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
    private String account3 = DataBuilder.emptyAccount3;
    private String account4 = DataBuilder.emptyAccount4;
    private String internal1 = DataBuilder.internalAccount1;
    private String internal2 = DataBuilder.internalAccount2;

    private BigDecimal amount = BigDecimal.valueOf(29152.2456);
    private BigDecimal cutPercent = BigDecimal.valueOf(0.1914);

    private List<String> transactionIds = new ArrayList<>();

    private ParameterizedTypeReference<Map<String, AccountData>> accountDataMapType =
            new ParameterizedTypeReference<Map<String, AccountData>>() {};

    private GetAccountsInfoForTransactionResponse accountsInfo() {
        var quote =  CurrencyCode.CAD;

        Map<String, CurrencyCode> currencyCodeMap =
                Map.of(account3, quote);

        returnConversion(quote);

        return DataBuilder.validAccountsInfo(Set.of(internal1, internal2, account4),
                currencyCodeMap,
                account1, account2, internal1, internal2, account3, account4);
    }

    private void returnAccountsInfo(GetAccountsInfoForTransactionResponse accountsInfo) {
        doReturn(Mono.just(accountsInfo))
                .when(accountServiceController)
                .getAccountsInfoForTransaction(any(GetAccountsInfoForTransactionRequest.class));
    }

    private List<TransferCutPolicy> cutPolicies(BigDecimal percent,
                                                TransferCutPolicyLayer transferCutPolicyLayer) {
        return List.of(
                new TransferCutPolicy(account2, internal1,
                        percent,
                        transferCutPolicyLayer)
                        .order(0)
        );
    }

    private List<TransferCutPolicy> nestedCutPolicies(BigDecimal percent) {
        return List.of(
                new TransferCutPolicy(account2, internal1,
                        cutPercent,
                        TransferCutPolicyLayer.BEFORE_PROCESSING)
                        .order(0),
                new TransferCutPolicy(internal1, internal2,
                        cutPercent,
                        TransferCutPolicyLayer.AFTER_PROCESSING)
                        .order(1)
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


    private InternalLinearTransferPipelineData nestedCut(List<TransferCutPolicy> cutPolicies) {
        List<CustomAccountTransferData> transferData = List.of(
                customAccountTransferData(account1, amount, TransactionLineDirection.DEBIT,
                        account1),
                customAccountTransferData(account2, amount, TransactionLineDirection.CREDIT,
                        account2),
                customAccountTransferData(internal1, BigDecimal.ZERO, TransactionLineDirection.CREDIT,
                        internal1),
                customAccountTransferData(internal2, BigDecimal.ZERO, TransactionLineDirection.CREDIT,
                        internal2)
        );


        return new InternalLinearTransferPipelineData(transferData, null,
                null, null, cutPolicies);
    }

    private InternalLinearTransferPipelineData nestedCutWithConversion(
            List<TransferCutPolicy> cutPolicies) {



        List<CustomAccountTransferData> transferData = List.of(
                customAccountTransferData(account1, amount, TransactionLineDirection.DEBIT,
                        account1),
                customAccountTransferData(account2, amount, TransactionLineDirection.CREDIT,
                        account2),
                customAccountTransferData(internal1, BigDecimal.ZERO,
                        TransactionLineDirection.CREDIT,
                        internal1),

                customAccountTransferData(account4, BigDecimal.ZERO,
                        TransactionLineDirection.CLEARING_DEBIT,
                        account4),

                customAccountTransferData(internal2, BigDecimal.ZERO,
                        TransactionLineDirection.CLEARING_CREDIT,
                        internal2),
                customAccountTransferData(account3, BigDecimal.ZERO,
                        TransactionLineDirection.CREDIT,
                        account3)
                        .withFxContext(new CustomAccountTransferDataFxContext(
                                FxDirection.BID,
                                CustomPerAccountFxTransferDataPolicy.BASE_BUY_FOREIGN
                        ))
        );

        var ledgerPolicies = List.of(
                new CustomTransferLedgerPolicy(
                        TransferLedgerPolicyEnum.CONTINUE_TRANSACTION)
                        .continueTransaction(internal2, account3).order(0),
                new CustomTransferLedgerPolicy(
                        TransferLedgerPolicyEnum.CONTINUE_TRANSACTION)
                        .continueTransaction(account3, account4).order(2)
        );

        return new InternalLinearTransferPipelineData(transferData, null,
                ledgerPolicies, null, cutPolicies);
    }

    private void returnConversion(CurrencyCode quoteCurrency) {
        var response = DataBuilder.singleMultiGetLatestConversions(quoteCurrency);

        doReturn(Mono.just(response))
                .when(fxRateServiceController)
                .multiGetLatestFxRateExplicted(any(FxRateMultiGetLatestRequest.class));
    }


    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanUp(transactionIds);
    }


    @Test
    public void shouldCutPostProcessing() {

        var data = nonNestedCut(cutPolicies(cutPercent,
                TransferCutPolicyLayer.AFTER_PROCESSING));

        cut(data);
    }

    @Test
    public void shouldCutPreProcessing() {

        var data = nonNestedCut(cutPolicies(cutPercent,
                TransferCutPolicyLayer.BEFORE_PROCESSING));

        cut(data);
    }

    @Test
    public void shouldCutNested() {
        var data = nestedCut(nestedCutPolicies(cutPercent));

        cut(data);
    }

    @Test
    public void shouldCutNestedWithConversion() {
        var data = nestedCutWithConversion(nestedCutPolicies(cutPercent));

        cut(data);
    }

    private void cut(InternalLinearTransferPipelineData data) {
        var accountsInfo = accountsInfo();
        returnAccountsInfo(accountsInfo);

        var currency =  CurrencyCode.getBaseCurrency();
        var isNestedCutting = data.getCutPolicies().size() > 1;

        var result = internalTransferPipeline.customLinearTransfer(data).block();
        transactionIds.add(result.getTransactionId());

        BigDecimal cut = CutCalculator.cut(amount, cutPercent, currency);


        var lines = transactionLineTestRepository.findByTransactionId(result.getTransactionId())
                .collectMap(a -> a.getAccountId()).block();

        var toLine = lines.get(internal1);



        if (isNestedCutting) {
            BigDecimal cutAfterCut = CutCalculator
                    .cut(cut, cutPercent, currency);

            var toLineNested = lines.get(internal2);
            Assertions.assertEquals(cutAfterCut.setScale(SeededDatabase.DATABASE_DECIMAL_DIGITS),
                    toLineNested.getConvertedAmount());
        }else {
            Assertions.assertEquals(cut.setScale(SeededDatabase.DATABASE_DECIMAL_DIGITS),
                    toLine.getConvertedAmount());
        }

    }

}
