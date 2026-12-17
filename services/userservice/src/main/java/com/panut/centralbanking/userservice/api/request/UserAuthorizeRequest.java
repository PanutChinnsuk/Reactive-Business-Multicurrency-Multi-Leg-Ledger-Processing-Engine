package com.panut.centralbanking.userservice.api.request;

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
}
