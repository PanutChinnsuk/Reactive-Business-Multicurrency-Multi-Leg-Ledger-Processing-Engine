package com.panut.centralbanking.cardservice.iso;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.cardservice.application.cards.query.result.FullCardResult;
import com.panut.centralbanking.cardservice.application.cards.register.CardRegister;
import com.panut.centralbanking.cardservice.infrastructure.model.Card;
import com.panut.centralbanking.cardservice.infrastructure.model.CardCredential;
import com.panut.centralbanking.cardservice.infrastructure.repository.CardCredentialRepository;
import com.panut.centralbanking.cardservice.infrastructure.repository.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CardISO {
    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private CardCredentialRepository credentialRepository;

    @Autowired
    private CardRegister cardRegister;

    private String accountId = SeededDatabase.ID_NORMAL_ACCOUNT_1;

    public FullCardResult nonPersistingCardWithCredential(long encryptVersion) {
        var data = cardRegister.register().block();

        var card = Card.builder()
                .cardNumber(data.cardNumber())
                .accountId(accountId)
                .numberIndex(data.numberIndex())
                .build();

        var credential = CardCredential.builder()
                .cardId(card.getId())
                .ccv(data.ccv())
                .encryptVersion(data.encryptVersion())
                .expiry(data.expiry())
                .build();



        return new FullCardResult(card, credential);
    }
}
