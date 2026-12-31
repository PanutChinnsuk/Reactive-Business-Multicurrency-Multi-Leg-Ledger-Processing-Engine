package com.panut.centralbanking.cardservice.application.cards.register;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.cardservice.application.cards.utils.SimpleCardEncryption;
import com.panut.centralbanking.cardservice.application.cards.utils.CardIndexGenerator;
import com.panut.centralbanking.cardservice.application.cards.utils.CardInfoGenerator;
import com.panut.centralbanking.cardservice.application.property.CardProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Component
@Slf4j
public class CardRegister {
    private final CardProperty property;
    private final SimpleCardEncryption simpleCardEncryption;
    private final CardInfoGenerator cardInfoGenerator;
    private final CardIndexGenerator cardIndexGenerator;

    public CardRegister(CardProperty property,
                        SimpleCardEncryption simpleCardEncryption,
                        CardInfoGenerator cardInfoGenerator,
                        CardIndexGenerator cardIndexGenerator) {
        this.property = property;
        this.simpleCardEncryption = simpleCardEncryption;
        this.cardIndexGenerator = cardIndexGenerator;
        this.cardInfoGenerator = cardInfoGenerator;
    }


    public Mono<RegisteredCardResult> register() {
        return Mono.defer(() -> {
            var preIndexCardNumber = cardInfoGenerator.simplePreIndexCardNumber();
            var preIndexCCV = cardInfoGenerator.simplePreIndexCCV();

            var numberIndex = cardIndexGenerator.simpleIndex(preIndexCardNumber);
            var cardNumber = cardInfoGenerator.removePreIndex(preIndexCardNumber);
            var ccv = cardInfoGenerator.removePreIndex(preIndexCCV);
            var currentKeyVersion = property.getCurrentEncryptionVersion();

            String encryptedCardNumber = simpleCardEncryption
                    .encrypt(cardNumber, currentKeyVersion);
            String encryptedCCV = simpleCardEncryption
                    .encrypt(ccv, currentKeyVersion);

            return Mono.just(new RegisteredCardResult(encryptedCardNumber,
                    numberIndex,
                    encryptedCCV,
                    property.getExpiry(),
                    currentKeyVersion));
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
