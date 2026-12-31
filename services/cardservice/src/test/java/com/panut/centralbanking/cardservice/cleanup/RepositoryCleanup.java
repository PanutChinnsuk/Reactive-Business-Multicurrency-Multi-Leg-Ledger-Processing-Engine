package com.panut.centralbanking.cardservice.cleanup;

import com.panut.centralbanking.cardservice.infrastructure.repository.CardCredentialRepository;
import com.panut.centralbanking.cardservice.infrastructure.repository.CardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RepositoryCleanup {
    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private CardCredentialRepository cardCredentialRepository;



    public void hardCleanup(List<String> cardIds) {

        cardCredentialRepository.deleteAllById(cardIds).block();
        cardRepository.deleteAllById(cardIds).block();
    }
}
