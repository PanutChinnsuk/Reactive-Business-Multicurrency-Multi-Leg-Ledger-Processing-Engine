package com.panut.centralbanking.cardservice.integration;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.cardservice.IntegrationDevTest;
import com.panut.centralbanking.cardservice.api.request.CardCreationRequest;
import com.panut.centralbanking.cardservice.application.cards.card.impl.CardCreationServiceImpl;
import com.panut.centralbanking.cardservice.application.cards.query.CardQuery;
import com.panut.centralbanking.cardservice.application.cards.utils.CardIndexGenerator;
import com.panut.centralbanking.cardservice.application.cards.utils.CardInfoGenerator;
import com.panut.centralbanking.cardservice.application.cards.utils.SimpleCardEncryption;
import com.panut.centralbanking.cardservice.application.property.CardProperty;
import com.panut.centralbanking.cardservice.cleanup.RepositoryCleanup;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.List;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CardCreationTest implements IntegrationDevTest {
    @Autowired
    private CardCreationServiceImpl cardCreationService;

    @Autowired
    private CardProperty property;

    @Autowired
    private RepositoryCleanup cleanRepo;

    @Autowired
    private CardQuery cardQuery;

    @Autowired
    private SimpleCardEncryption simpleCardEncryption;



    private List<String> cardIds = new ArrayList<>();

    private CardCreationRequest cardCreationRequest() {
        return new CardCreationRequest(
                SeededDatabase.ID_NORMAL_ACCOUNT_1
        );
    }

    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanup(cardIds);
    }

    @Test
    public void shouldCreateCard() {

        StepVerifier.create(cardCreationService.createCard(cardCreationRequest())
                        .flatMap(response -> {
                            var result = response.getOptionalBody();
                            cardIds.add(result.getCardId());

                            return cardQuery
                                    .getFullCard(result.getCardId())
                                    .map(fullCard -> {
                                        var card = fullCard.card();
                                        var credential = fullCard.cardCredential();
                                        var keyVersion = credential.getEncryptVersion();

                                        try {
                                            var cardNumber = simpleCardEncryption
                                                    .decrypt(card.getCardNumber(),
                                                            keyVersion);

                                            var ccv = simpleCardEncryption
                                                    .decrypt(credential.getCcv(),
                                                            keyVersion);

                                            Assertions.assertEquals(
                                                    CardInfoGenerator.defaultCardNumberSize,
                                                    cardNumber.length());
                                            Assertions.assertEquals(
                                                    CardInfoGenerator.defaultCCVSize,
                                                    ccv.length());
                                        }catch (Exception e) {
                                            throw new BusinessException(e
                                                    .getLocalizedMessage());
                                        }



                                        return fullCard;
                                    });
                                }
                        )
                )
                .expectNextCount(1)
                .verifyComplete();

    }
}
