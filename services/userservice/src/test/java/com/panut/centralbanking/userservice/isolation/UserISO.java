package com.panut.centralbanking.userservice.isolation;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appsecuritycore.encoder.BCrypts;
import com.panut.centralbanking.userservice.application.user.implement.UserCreateServiceImpl;
import com.panut.centralbanking.userservice.application.user.service.UserCreateService;
import com.panut.centralbanking.userservice.application.usercredentialprofile.service.UserCredentialProfileCreateService;
import com.panut.centralbanking.userservice.application.userprofile.service.UserProfileCreateService;
import com.panut.centralbanking.userservice.application.userrole.implement.UserRoleServiceImpl;
import com.panut.centralbanking.userservice.infrastructure.model.User;
import com.panut.centralbanking.userservice.infrastructure.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class UserISO {
    @Autowired
    private UserCredentialProfileCreateService credentialProfileCreateService;

    @Autowired
    private UserProfileCreateService profileCreateService;

    @Autowired
    private UserRoleServiceImpl userRoleService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCrypts bCrypts;

    private String customerId = SeededDatabase.ID_CUSTOMER_1;

    public User user(String firstName,
                     String lastName,
                     String password) {
        var user = userRepository
                .save(User.builder()
                        .build()).block();

        var profile = profileCreateService
                .createUserProfile(user.getId(),
                        firstName, lastName).block();

        var cred = credentialProfileCreateService
                .createCredentialProfile(user.getId(),
                        password).block();

        userRoleService.addDefaultRole(user.getId()).block();

        return user;
    }
}
