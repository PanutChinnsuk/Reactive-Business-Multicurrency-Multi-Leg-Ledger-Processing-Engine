package com.panut.centralbanking.cardservice.application.cards.card.impl;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.cardservice.api.request.CardCreationRequest;
import com.panut.centralbanking.cardservice.api.response.CardCreationResponse;
import com.panut.centralbanking.cardservice.application.cards.card.CardRepositoryManager;
import com.panut.centralbanking.cardservice.application.cards.card.service.CardCreationService;
import com.panut.centralbanking.cardservice.application.cards.credential.CardCredentialRepositoryManager;
import com.panut.centralbanking.cardservice.application.cards.register.CardRegister;
import com.panut.centralbanking.cardservice.infrastructure.model.Card;
import com.panut.centralbanking.cardservice.infrastructure.model.CardCredential;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class CardCreationServiceImpl implements CardCreationService {
    private final CardRegister cardRegister;
    private final CardRepositoryManager cardManager;
    private final CardCredentialRepositoryManager credentialManager;

    public CardCreationServiceImpl(CardRegister cardRegister,
                                   CardRepositoryManager cardManager
            , CardCredentialRepositoryManager credentialManager) {
        this.cardRegister = cardRegister;
        this.cardManager = cardManager;
        this.credentialManager = credentialManager;
    }

    @Override
    public Mono<CommonResult<CardCreationResponse>> createCard(final CardCreationRequest r) {
        return Mono.just(cardRegister.register())
                .flatMap(result -> {
                    return cardManager.save(Card.builder()
                            .accountId(r.getAccountId())
                            .cardNumber(result.cardNumber())
                            .numberIndex(result.numberIndex())
                            .build())
                    .flatMap(card -> {
                        return credentialManager.save(CardCredential.builder()
                                .cardId(card.getId())
                                .ccv(result.ccv())
                                .encryptVersion(result.encryptVersion())
                                .expiry(result.expiry())
                                .build()
                        ).thenReturn(card);
                    });
                })
                .map(CardCreationResponse::fromCard)
                .map(response -> new CommonResult<>(response))
                .doOnSuccess(a ->
                        log.info("Successfully created card."))
                .doOnError(err ->
                        log.error("Failed to create card," +
                                " {}", err.getLocalizedMessage()));
    }
}
