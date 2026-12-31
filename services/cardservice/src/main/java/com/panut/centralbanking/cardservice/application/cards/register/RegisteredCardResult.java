package com.panut.centralbanking.cardservice.application.cards.register;

import java.time.LocalDateTime;

public record RegisteredCardResult(String cardNumber,
                                   String numberIndex,
                                   String ccv,
                                   LocalDateTime expiry,
                                   Long encryptVersion) {
}
