package com.panut.centralbanking.cardservice.application.cards.credential;

import com.panut.centralbanking.cardservice.infrastructure.model.CardCredential;
import com.panut.centralbanking.cardservice.infrastructure.repository.CardCredentialRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
public class CardCredentialRepositoryManager {
    private final CardCredentialRepository repository;

    public CardCredentialRepositoryManager(CardCredentialRepository repository) {
        this.repository = repository;
    }


    public Mono<CardCredential> save(final CardCredential cardCredential) {
        return repository.save(cardCredential);
    }
}
