package com.panut.centralbanking.cardservice.api.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.panut.centralbanking.cardservice.infrastructure.model.Card;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CardCreationResponse {
    private String cardId;



    @JsonIgnore
    public static CardCreationResponse fromCard(final Card card) {
        return new CardCreationResponse(card.getId());
    }
}
