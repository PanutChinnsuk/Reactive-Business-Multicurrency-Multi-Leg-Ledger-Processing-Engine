package com.panut.centralbanking.securitygateway.infrastructure.security.filters.headerwrapper;

import com.panut.centralbanking.appsecuritycore.usersecurity.context.UserPrincipal;
import com.panut.centralbanking.securitygateway.infrastructure.modelread.AccessSession;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class Forwarded {
    private String hostIp;
    private String routingPath;
    private UserPrincipal possibleUserPrincipal;



    public boolean hasUserPrincipal() {
        return this.possibleUserPrincipal != null;
    }

    public Forwarded possibleUserPrincipal(final UserPrincipal userPrincipal) {
        this.possibleUserPrincipal = userPrincipal;

        return this;
    }
}
