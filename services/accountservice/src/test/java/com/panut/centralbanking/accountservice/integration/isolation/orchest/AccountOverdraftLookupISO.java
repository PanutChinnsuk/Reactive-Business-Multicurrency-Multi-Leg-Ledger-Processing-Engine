package com.panut.centralbanking.accountservice.integration.isolation.orchest;

import com.panut.centralbanking.accountservice.infrastructure.model.Account;
import com.panut.centralbanking.accountservice.integration.isolation.AccountISO;
import com.panut.centralbanking.accountservice.integration.isolation.AccountOverdraftISO;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class AccountOverdraftLookupISO {
    @Autowired
    private AccountISO accountISO;

    @Autowired
    private AccountOverdraftISO overdraftISO;


    private String transactionId = SeededDatabase.ID_PENDING_TRANSACTION_2;
    private String transactionLineId = SeededDatabase.ID_TRANSACTION_LINE_1;





    public Account caseWithEverything(BigDecimal overdraftedAmount) {
        var acc = accountISO.account();

        var ovd1 = overdraftISO.accountOverdraft(acc,
                overdraftedAmount, BigDecimal.ZERO, transactionId, transactionLineId);
        var ovd2 = overdraftISO.accountOverdraft(acc,
                overdraftedAmount, BigDecimal.ZERO, transactionId, transactionLineId);


        return acc;
    }

    public Account caseWithEverythingMismatchedTx() {
        var acc = accountISO.account();

        var ovd1 = overdraftISO.accountOverdraft(acc,
                BigDecimal.TEN, BigDecimal.ZERO, transactionId, transactionLineId);
        var ovd2 = overdraftISO.accountOverdraft(acc,
                BigDecimal.TEN, BigDecimal.ZERO, transactionLineId, transactionLineId);


        return acc;
    }

    public Account caseWithEverythingMismatchedLine() {
        var acc = accountISO.account();

        var ovd1 = overdraftISO.accountOverdraft(acc,
                BigDecimal.TEN, BigDecimal.ZERO, transactionId, transactionLineId);
        var ovd2 = overdraftISO.accountOverdraft(acc,
                BigDecimal.TEN, BigDecimal.ZERO, transactionId, transactionId);


        return acc;
    }


    public Account caseRaw(BigDecimal overdrafted) {
        var acc = accountISO.accountWithBalanceWithOverdrafted(
                BigDecimal.ZERO,
                overdrafted
        );



        return acc;
    }

    public List<Account> salt() {
        var acc1 = accountISO.account();
        var acc2 = accountISO.account();
        var acc3 = accountISO.account();

        return List.of(acc1, acc2, acc3);
    }
}
