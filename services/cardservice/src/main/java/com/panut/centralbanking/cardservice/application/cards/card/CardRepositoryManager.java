package com.panut.centralbanking.cardservice.application.cards.card;

import com.panut.centralbanking.cardservice.infrastructure.model.Card;
import com.panut.centralbanking.cardservice.infrastructure.repository.CardRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class CardRepositoryManager {
    private final CardRepository repository;

    public CardRepositoryManager(CardRepository repository) {
        this.repository = repository;
    }


    public Mono<Card> save(final Card card) {
        return this.repository.save(card);
    }
}
