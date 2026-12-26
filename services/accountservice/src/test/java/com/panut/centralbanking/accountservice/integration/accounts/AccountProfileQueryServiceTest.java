package com.panut.centralbanking.accountservice.integration.accounts;

import com.panut.centralbanking.accountservice.IntegrationDevTest;
import com.panut.centralbanking.accountservice.api.request.GetAccountIdWithOwnershipRequest;
import com.panut.centralbanking.accountservice.api.request.serviceonly.GetAccountIdFromNumbersRequest;
import com.panut.centralbanking.accountservice.application.accounts.accountprofile.service.AccountProfileQueryService;
import com.panut.centralbanking.accountservice.infrastructure.model.AccountProfile;
import com.panut.centralbanking.accountservice.infrastructure.repository.AccountRepository;
import com.panut.centralbanking.accountservice.integration.cleanup.RepositoryCleanUp;
import com.panut.centralbanking.accountservice.integration.isolation.AccountISO;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AccountProfileQueryServiceTest implements IntegrationDevTest {
    @Autowired
    private AccountISO iso;

    @Autowired
    private RepositoryCleanUp cleanRepo;

    @Autowired
    private AccountProfileQueryService accountProfileQueryService;

    @Autowired
    private AccountRepository accountRepository;

    private List<String> accountIds = new ArrayList<>();

    @AfterAll
    public void cleanUp() {
        cleanRepo.hardDelete(accountIds);
    }

    private BigDecimal availableBalance = BigDecimal.TEN;


    private AccountProfile create() {
        var acc = iso.accountWithBalance(availableBalance);
        var profile = iso.accountProfile(acc);

        accountIds.add(acc.getId());

        return profile;
    }

    @Test
    public void shouldQuery() {
        var profile1 = create();
        var profile2 = create();
        var ownership = create();

        var request = new GetAccountIdFromNumbersRequest(
                Set.of(profile1.getAccountNumber(),
                        profile2.getAccountNumber())
        );

        var ownershipAccount = accountRepository.findById(ownership.getId()).block();
        var ownershipRequest = new GetAccountIdWithOwnershipRequest(
                ownership.getAccountNumber(), ownershipAccount.getCustomerId()
        );

        var result = accountProfileQueryService
                .getAccountIdsFromNumber(request, ownershipRequest).block();

        var resultMap = result.getAccountNumbersMap();

        Assertions.assertNotNull(resultMap.get(profile1.getAccountNumber()), "p1");
        Assertions.assertNotNull(resultMap.get(profile2.getAccountNumber()), "p2");
        Assertions.assertNotNull(resultMap.get(ownership.getAccountNumber()), "owner");

        Assertions.assertEquals(result.getAvailableBalance(),
                availableBalance.setScale(SeededDatabase.DATABASE_DECIMAL_DIGITS));

    }
}
