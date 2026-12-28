package com.panut.centralbanking.cardservice.infrastructure.repository;

import com.panut.centralbanking.cardservice.infrastructure.model.Card;
import com.panut.centralbanking.cardservice.infrastructure.model.CardCredential;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface CardCredentialRepository extends ReactiveCrudRepository
<CardCredential, String> {
}
