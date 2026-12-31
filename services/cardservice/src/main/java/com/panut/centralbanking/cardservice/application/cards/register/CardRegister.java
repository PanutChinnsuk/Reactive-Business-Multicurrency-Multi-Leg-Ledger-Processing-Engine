package com.panut.centralbanking.cardservice.application.cards.register;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.cardservice.application.cards.utils.SimpleCardEncryption;
import com.panut.centralbanking.cardservice.application.cards.utils.CardIndexGenerator;
import com.panut.centralbanking.cardservice.application.cards.utils.CardInfoGenerator;
import com.panut.centralbanking.cardservice.application.property.CardProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CardRegister {
    private final CardProperty property;
    private final SimpleCardEncryption simpleCardEncryption;

    public CardRegister(CardProperty property,
                        SimpleCardEncryption simpleCardEncryption) {
        this.property = property;
        this.simpleCardEncryption = simpleCardEncryption;
    }


    public RegisteredCardResult register() {
        var preIndexCardNumber = CardInfoGenerator.simplePreIndexCardNumber();
        var preIndexCCV = CardInfoGenerator.simpleCCV();

        var numberIndex = CardIndexGenerator.simpleIndex(preIndexCardNumber);
        var cardNumber = CardInfoGenerator.removePreIndex(preIndexCardNumber);
        var ccv = CardInfoGenerator.removePreIndex(preIndexCCV);
        var currentKeyVersion = property.getCurrentEncryptionVersion();

        String encodedCardNumber;
        String encodedCCV;

        try {
            encodedCardNumber = simpleCardEncryption
                    .encrypt(cardNumber, currentKeyVersion);
            encodedCCV = simpleCardEncryption
                    .encrypt(ccv, currentKeyVersion);
        }catch (Exception e) {
            log.info("Encryption error, {}", e.getLocalizedMessage());
            throw new BusinessException(e.getLocalizedMessage());
        }



        return new RegisteredCardResult(encodedCardNumber,
                numberIndex,
                encodedCCV,
                property.getExpiry(),
                currentKeyVersion);
    }
}
