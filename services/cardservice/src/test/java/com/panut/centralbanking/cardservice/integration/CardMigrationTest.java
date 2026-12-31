package com.panut.centralbanking.cardservice.integration;

import com.panut.centralbanking.cardservice.IntegrationDevTest;
import com.panut.centralbanking.cardservice.application.cards.card.impl.CardMigrationServiceImpl;
import com.panut.centralbanking.cardservice.application.cards.query.result.FullCardResult;
import com.panut.centralbanking.cardservice.application.cards.utils.SimpleCardEncryption;
import com.panut.centralbanking.cardservice.application.property.CardProperty;
import com.panut.centralbanking.cardservice.iso.CardISO;
import jakarta.annotation.PostConstruct;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class CardMigrationTest implements IntegrationDevTest {
    @Autowired
    private CardISO iso;

    @Autowired
    private CardMigrationServiceImpl migrationService;

    @Autowired
    private SimpleCardEncryption simpleCardEncryption;

    @MockitoSpyBean
    private CardProperty property;

    private FullCardResult caseCommon;
    private Long currentVersion;
    private Long newVersion;

    @PostConstruct
    public void postConstruct() {
        currentVersion = property.getCurrentEncryptionVersion();
        newVersion = property.getNextEncryptionVersion();
    }

    @BeforeAll
    public void setUp() {
        caseCommon = iso.nonPersistingCardWithCredential(currentVersion);
    }


    @Test
    public void shouldMigrate() {
        doReturn(newVersion)
                .when(property)
                .getCurrentEncryptionVersion();

        var card = caseCommon.card();
        var credential = caseCommon.cardCredential();

        var oldCardNumber = simpleCardEncryption.decrypt(
                card.getCardNumber(), currentVersion
        );
        var oldCCV = simpleCardEncryption.decrypt(
                credential.getCcv(), currentVersion
        );


        Assertions.assertEquals(currentVersion, credential.getEncryptVersion());

        var migrated = migrationService.migrate(caseCommon).block();
        var migratedCard = migrated.card();
        var migratedCredential = migrated.cardCredential();


        var migratedCardNumber = simpleCardEncryption.decrypt(
                migratedCard.getCardNumber(), newVersion
        );

        var migratedCCV = simpleCardEncryption.decrypt(
                migratedCredential.getCcv(), newVersion
        );


        Assertions.assertEquals(oldCardNumber, migratedCardNumber);
        Assertions.assertEquals(oldCCV, migratedCCV);
        Assertions.assertEquals(newVersion, migratedCredential.getEncryptVersion());
    }

}
