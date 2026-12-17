package com.panut.centralbanking.authenticationservice.api.service.gateway.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class CreateAccessRequest {
    private String userId;
    private String username;
    private List<String> userRoles;

}
