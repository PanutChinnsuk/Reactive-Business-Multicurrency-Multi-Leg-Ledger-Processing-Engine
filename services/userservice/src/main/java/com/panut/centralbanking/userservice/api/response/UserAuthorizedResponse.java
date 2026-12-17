package com.panut.centralbanking.userservice.api.response;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAuthorizedResponse {
    @NotBlank
    private String userId;

    @NotBlank
    private String username;

    @NotNull
    @NotEmpty
    private List<String> userRoles;
}
