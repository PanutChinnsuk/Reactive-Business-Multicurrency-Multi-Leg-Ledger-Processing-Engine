package com.panut.centralbanking.cardservice.infrastructure.model;


import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("card_credentials")
@NoArgsConstructor
@Getter
public class CardCredential extends UUIDBasedStringEntity {
    @Column("expiry")
    private LocalDateTime expiry;

    @Column("ccv")
    private String ccv;

    @Column("encrypt_version")
    private String encryptVersion;


    @Builder
    public CardCredential(String cardId,
                          LocalDateTime expiry,
                          String ccv,
                          String encryptVersion) {
        this.expiry = expiry;
        this.ccv = ccv;
        this.encryptVersion = encryptVersion;


        setInsert(cardId);
    }
}

