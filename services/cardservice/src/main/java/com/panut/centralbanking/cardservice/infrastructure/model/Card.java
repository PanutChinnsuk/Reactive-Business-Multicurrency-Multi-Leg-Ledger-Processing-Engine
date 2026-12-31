package com.panut.centralbanking.cardservice.infrastructure.model;

import com.panut.centralbanking.appR2dbccore.persistence.VersionedUUIDStringEntity;
import com.panut.centralbanking.cardservice.core.CardStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("cards")
@NoArgsConstructor
@Getter
public class Card extends VersionedUUIDStringEntity {
    @Column("account_id")
    private String accountId;

    @Column("card_number")
    private String cardNumber;

    @Column("number_index")
    private String numberIndex;

    @Column("status")
    private CardStatus cardStatus;

    @Column("issued_at")
    private LocalDateTime issuedAt;

    @Builder
    public Card(String accountId,
                String cardNumber,
                String numberIndex) {
        this.accountId = accountId;
        this.cardNumber = cardNumber;
        this.numberIndex = numberIndex;

        this.cardStatus = CardStatus.ACTIVE;

        setInsert();
    }

    public Card migrateCardNumber(final String newEncrypted) {
        this.cardNumber = newEncrypted;

        return this;
    }
}
