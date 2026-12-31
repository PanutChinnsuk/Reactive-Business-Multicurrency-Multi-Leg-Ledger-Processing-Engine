package com.panut.centralbanking.cardservice.application.cards.card.impl;

import com.panut.centralbanking.cardservice.application.cards.query.result.FullCardResult;
import com.panut.centralbanking.cardservice.application.cards.utils.SimpleCardEncryption;
import com.panut.centralbanking.cardservice.application.property.CardProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Slf4j
@Service
public class CardMigrationServiceImpl {
    private final SimpleCardEncryption simpleCardEncryption;
    private final CardProperty property;

    public CardMigrationServiceImpl(SimpleCardEncryption simpleCardEncryption,
                                    CardProperty property) {
        this.simpleCardEncryption = simpleCardEncryption;
        this.property = property;
    }




    public Mono<FullCardResult> migrate(final FullCardResult result) {
        return Mono.just(result)
                .flatMap(fullCard -> {
                    var card = fullCard.card();
                    var credential = fullCard.cardCredential();
                    var cardCurrentVersion = credential.getEncryptVersion();
                    var systemCurrentVersion = property.getCurrentEncryptionVersion();

                    log.info("systemCurrentVersion, {}", systemCurrentVersion);
                    if (cardCurrentVersion.equals(systemCurrentVersion)) {
                        log.info("Card does not required migration.");
                        return Mono.just(fullCard);
                    }
                    log.info("Card required migration.");

                    var encryptedCardNumber = card
                            .getCardNumber();
                    var encryptedCCV = credential
                            .getCcv();


                    var decryptedCardNumber = simpleCardEncryption
                            .decrypt(encryptedCardNumber, cardCurrentVersion);
                    var decryptedCCV = simpleCardEncryption
                            .decrypt(encryptedCCV, cardCurrentVersion);

                    var newEncryptedCardNumber = simpleCardEncryption
                            .encrypt(decryptedCardNumber, systemCurrentVersion);
                    var newEncryptedCCV = simpleCardEncryption
                            .encrypt(decryptedCCV, systemCurrentVersion);

                    var newResult = new FullCardResult(card.migrateCardNumber(
                            newEncryptedCardNumber),
                            credential.migrateCCV(newEncryptedCCV, systemCurrentVersion));


                    return Mono.just(newResult);
                }).subscribeOn(Schedulers.boundedElastic());
    }
}
