package com.panut.centralbanking.cardservice.infrastructure.model;


import com.panut.centralbanking.appR2dbccore.persistence.UUIDBasedStringEntity;
import com.panut.centralbanking.appR2dbccore.persistence.VersionedUUIDStringEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("card_credentials")
@NoArgsConstructor
@Getter
public class CardCredential extends VersionedUUIDStringEntity {
    @Column("expiry")
    private LocalDateTime expiry;

    @Column("ccv")
    private String ccv;

    @Column("encrypt_version")
    private Long encryptVersion;


    @Builder
    public CardCredential(String cardId,
                          LocalDateTime expiry,
                          String ccv,
                          Long encryptVersion) {
        this.expiry = expiry;
        this.ccv = ccv;
        this.encryptVersion = encryptVersion;


        setInsert(cardId);
    }
}

