package com.panut.centralbanking.cardservice.application.cards.query;

import com.panut.centralbanking.appcore.exceptions.NotFound;
import com.panut.centralbanking.cardservice.application.cards.query.result.FullCardResult;
import com.panut.centralbanking.cardservice.infrastructure.model.Card;
import com.panut.centralbanking.cardservice.infrastructure.model.CardCredential;
import com.panut.centralbanking.cardservice.infrastructure.repository.CardCredentialRepository;
import com.panut.centralbanking.cardservice.infrastructure.repository.CardRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Slf4j
@Component
public class CardQuery {
    private final CardRepository cardRepository;
    private final CardCredentialRepository credentialRepository;

    public CardQuery(CardRepository cardRepository,
                     CardCredentialRepository credentialRepository) {
        this.cardRepository = cardRepository;
        this.credentialRepository = credentialRepository;
    }

    public Mono<Card> getCard(final String cardId) {
        return cardRepository.findById(cardId)
                .switchIfEmpty(
                        Mono.error(
                                () -> new NotFound("Card not found by id.")
                        )
                );
    }

    public Mono<CardCredential> getCardCredential(final String cardId) {
        return credentialRepository.findById(cardId)
                .switchIfEmpty(
                        Mono.error(
                                () -> new NotFound("Card credential not found by id.")
                        )
                );
    }


    public Mono<FullCardResult> getFullCard(final String cardId) {
        return Mono.zip(
                getCard(cardId),
                getCardCredential(cardId))
                .map(tuple -> {
                    return new FullCardResult(tuple.getT1(),
                            tuple.getT2());
                })
                .doOnNext(a ->
                        log.info("Get full card information."));
    }
}
