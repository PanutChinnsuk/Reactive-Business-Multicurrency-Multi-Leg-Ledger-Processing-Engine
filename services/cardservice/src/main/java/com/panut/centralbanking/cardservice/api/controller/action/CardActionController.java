package com.panut.centralbanking.cardservice.api.controller.action;

import com.panut.centralbanking.appcore.common.response.CommonResult;
import com.panut.centralbanking.appcore.rest.ResponseWrappers;
import com.panut.centralbanking.cardservice.api.request.CardCreationRequest;
import com.panut.centralbanking.cardservice.api.response.CardCreationResponse;
import com.panut.centralbanking.cardservice.application.cards.card.service.CardCreationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/card/v1/manage")
@PreAuthorize("hasAnyAuthority('ADMIN')")
public class CardActionController {
    private final CardCreationService cardCreationService;

    public CardActionController(CardCreationService cardCreationService) {
        this.cardCreationService = cardCreationService;
    }


    @PostMapping("/create")
    public Mono<ResponseEntity<CommonResult<CardCreationResponse>>>
    createCard(@RequestBody @Valid CardCreationRequest r) {
        return cardCreationService.createCard(r)
                .map(ResponseWrappers::wrapResponseEntity);
    }
}
