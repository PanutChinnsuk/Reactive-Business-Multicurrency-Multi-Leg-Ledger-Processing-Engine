package com.panut.centralbanking.cardservice.infrastructure.repository;

import com.panut.centralbanking.cardservice.infrastructure.model.Card;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface CardRepository extends ReactiveCrudRepository
<Card, String> {
}
