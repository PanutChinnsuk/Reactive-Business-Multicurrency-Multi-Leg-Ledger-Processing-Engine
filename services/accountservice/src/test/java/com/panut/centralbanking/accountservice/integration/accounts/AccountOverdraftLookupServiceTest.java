package com.panut.centralbanking.accountservice.integration.accounts;

import com.panut.centralbanking.accountservice.IntegrationDevTest;
import com.panut.centralbanking.accountservice.api.request.serviceonly.OverdraftLookupRequest;
import com.panut.centralbanking.accountservice.application.accounts.accountoverdraft.implement.AccountOverdraftLookupServiceImpl;
import com.panut.centralbanking.accountservice.infrastructure.model.Account;
import com.panut.centralbanking.accountservice.integration.cleanup.RepositoryCleanUp;
import com.panut.centralbanking.accountservice.integration.isolation.orchest.AccountOverdraftLookupISO;
import com.panut.centralbanking.accountservice.integration.testrepository.AccountOverdraftTestRepository;
import com.panut.centralbanking.appcore.exceptions.SystemMisused;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AccountOverdraftLookupServiceTest implements IntegrationDevTest {
    @Autowired
    private AccountOverdraftLookupServiceImpl service;

    @Autowired
    private RepositoryCleanUp cleanRepo;

    @Autowired
    private AccountOverdraftLookupISO iso;

    @Autowired
    private AccountOverdraftTestRepository overdraftTestRepository;


    private List<String> accountIds = new ArrayList<>();

    private BigDecimal overdrafted = BigDecimal.valueOf(100);
    private Account caseWithEverything;
    private Account caseWithEverythingMismatchedTx;
    private Account caseWithEverythingMismatchedLine;
    private Account caseRaw;
    private int digits = SeededDatabase.DATABASE_DECIMAL_DIGITS;


    private OverdraftLookupRequest overdraftLookupRequest(Account account,
                                                          List<String> overdraftedIds) {
        return new OverdraftLookupRequest(account.getCustomerId(),
                account.getId(),
                overdraftedIds);
    }

    @AfterAll
    public void cleanUp() {
        cleanRepo.hardDelete(accountIds);
    }

    @BeforeAll
    public void setUp() {
        caseWithEverything = iso.caseWithEverything(overdrafted);
        caseWithEverythingMismatchedTx = iso.caseWithEverythingMismatchedTx();
        caseWithEverythingMismatchedLine = iso.caseWithEverythingMismatchedLine();
        caseRaw = iso.caseRaw(overdrafted);

        accountIds.add(caseWithEverything.getId());
        accountIds.add(caseWithEverythingMismatchedTx.getId());
        accountIds.add(caseWithEverythingMismatchedLine.getId());
        accountIds.add(caseRaw.getId());

        var salt = iso.salt();

        salt.forEach(account -> {
            accountIds.add(account.getId());
        });
    }

    @Test
    public void shouldReturnAll() {
        var request = overdraftLookupRequest(caseWithEverything,
                getOverdraftedIds(caseWithEverything));

        var response = service.lookup(request).block();

        Assertions.assertEquals(overdrafted.multiply(BigDecimal.TWO)
                .setScale(digits), response.getTotalRequiredPay());
    }

    @Test
    public void shouldThrowMismatchedTx() {
        var request = overdraftLookupRequest(caseWithEverythingMismatchedTx,
                getOverdraftedIds(caseWithEverythingMismatchedTx));

        Assertions.assertThrows(SystemMisused.class,
                () -> service.lookup(request).block());


    }

    @Test
    public void shouldThrowMismatchedLine() {
        var request = overdraftLookupRequest(caseWithEverythingMismatchedLine,
                getOverdraftedIds(caseWithEverythingMismatchedLine));

        Assertions.assertThrows(SystemMisused.class,
                () -> service.lookup(request).block());


    }

    @Test
    public void shouldAllowedRaw() {
        var request = overdraftLookupRequest(caseRaw, null);

        var response = service.lookup(request).block();

        Assertions.assertEquals(overdrafted.setScale(digits),
                response.getTotalRequiredPay());


    }

    @Test
    public void shouldAttemptRawWithUnpaid() {
        var request = overdraftLookupRequest(caseWithEverything, null);

        Assertions.assertThrows(SystemMisused.class,
                () -> service.lookup(request).block());
    }




    private List<String> getOverdraftedIds(Account account) {
        return overdraftTestRepository.findByAccountId(account.getId())
                .collectList()
                .block()
                .stream().map(a -> a.getId())
                .toList();
    }
}
