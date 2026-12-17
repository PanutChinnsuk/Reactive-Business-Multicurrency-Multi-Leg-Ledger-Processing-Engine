package com.panut.centralbanking.authenticationservice.api.service.user.request;

import com.panut.centralbanking.authenticationservice.api.request.LoginRequest;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class UserAuthorizeRequest {
    @NotBlank
    private String username;

    @NotBlank
    private String password;


    public static UserAuthorizeRequest fromLoginRequest(
            final LoginRequest loginRequest) {
        return new UserAuthorizeRequest(loginRequest.getUsername(),
                loginRequest.getPassword());
    }
}
