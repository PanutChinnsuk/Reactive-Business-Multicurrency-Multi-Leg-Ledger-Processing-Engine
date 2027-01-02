package com.panut.centralbanking.securitygatewayservice.infrastructure.model;

import com.panut.centralbanking.appR2dbccore.persistence.VersionedUUIDStringEntity;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Table("security_access_refresh_sessions")
@NoArgsConstructor
@Getter
public class RefreshSession extends VersionedUUIDStringEntity {
    @Column("session_id")
    private String sessionId;

    @Column("user_id")
    private String userId;

    @Column("revoked")
    private Boolean revoked;

    @Column("expires_at")
    private LocalDateTime expiresAt;




    @Builder
    public RefreshSession(AccessSession session) {
        this.sessionId = session.getId();
        this.userId = session.getUserId();
        this.expiresAt = session.getExpiresAt();
        this.revoked = false;
        setInsert();
    }
}
