package com.panut.centralbanking.cardservice.application.cards.query.result;

import com.panut.centralbanking.cardservice.infrastructure.model.Card;
import com.panut.centralbanking.cardservice.infrastructure.model.CardCredential;

public record FullCardResult(Card card,
                             CardCredential cardCredential) {
}
