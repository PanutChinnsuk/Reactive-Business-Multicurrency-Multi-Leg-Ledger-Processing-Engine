package com.panut.centralbanking.cardservice.application.cards.card.service;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.cardservice.api.request.CardCreationRequest;
import com.panut.centralbanking.cardservice.api.response.CardCreationResponse;
import reactor.core.publisher.Mono;

public interface CardCreationService {
    Mono<CommonResult<CardCreationResponse>> createCard(CardCreationRequest r);
}
