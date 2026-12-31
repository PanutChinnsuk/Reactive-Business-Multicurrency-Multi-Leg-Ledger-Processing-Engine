package com.panut.centralbanking.cardservice.integration;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.cardservice.IntegrationDevTest;
import com.panut.centralbanking.cardservice.api.request.CardCreationRequest;
import com.panut.centralbanking.cardservice.api.response.CardCreationResponse;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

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

    @MockitoSpyBean
    private CardIndexGenerator cardIndexGenerator;

    @MockitoSpyBean
    private CardInfoGenerator cardInfoGenerator;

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
        var preIndexCardNumber = cardInfoGenerator.simplePreIndexCardNumber();
        var preIndexCcv = cardInfoGenerator.simplePreIndexCCV();

        var postIndexCardNumber = cardInfoGenerator.removePreIndex(preIndexCardNumber);
        var postIndexCCV = cardInfoGenerator.removePreIndex(preIndexCcv);

        doReturn(preIndexCardNumber)
                .when(cardInfoGenerator)
                        .simplePreIndexCardNumber();
        doReturn(preIndexCcv)
                .when(cardInfoGenerator)
                .simplePreIndexCCV();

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

                                        var cardNumber = simpleCardEncryption
                                                .decrypt(card.getCardNumber(),
                                                        keyVersion);

                                        var ccv = simpleCardEncryption
                                                .decrypt(credential.getCcv(),
                                                        keyVersion);

                                        Assertions.assertEquals(
                                                postIndexCardNumber,
                                                cardNumber);
                                        Assertions.assertEquals(
                                                postIndexCCV,
                                                ccv);



                                        return fullCard;
                                    });
                                }
                        )
                )
                .expectNextCount(1)
                .verifyComplete();

    }


    @Test
    public void shouldConflictSameCardIndex() {
        var preIndexCardNumber = cardInfoGenerator.simplePreIndexCardNumber();

        doReturn(preIndexCardNumber)
                .when(cardInfoGenerator)
                .simplePreIndexCardNumber();

        var result = cardCreationService.createCard(cardCreationRequest()).block()
                .getOptionalBody();
        cardIds.add(result.getCardId());

        Assertions.assertThrows(DataIntegrityViolationException.class,
                () -> cardCreationService.createCard(cardCreationRequest()).block());
    }


}
