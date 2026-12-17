package com.panut.centralbanking.userservice.integration.users;

import com.panut.centralbanking.appcore.exceptions.BusinessException;
import com.panut.centralbanking.userservice.IntegrationDevTest;
import com.panut.centralbanking.userservice.api.request.UserAuthorizeRequest;
import com.panut.centralbanking.userservice.application.user.implement.UserAuthorizeServiceImpl;
import com.panut.centralbanking.userservice.application.userprofile.service.UserProfileCreateService;
import com.panut.centralbanking.userservice.cleanup.RepositoryCleanup;
import com.panut.centralbanking.userservice.core.UserRoleEnum;
import com.panut.centralbanking.userservice.isolation.UserISO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AuthorizeServiceTest implements IntegrationDevTest {
    @Autowired
    private UserAuthorizeServiceImpl userAuthorizeService;

    @Autowired
    private UserProfileCreateService profileCreateService;

    @Autowired
    private UserISO iso;

    @Autowired
    private RepositoryCleanup cleanRepo;

    private List<String> userIds = new ArrayList<>();



    private String caseCommon;

    private String firstName = name();
    private String lastName = name();

    private String password = "password";

    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanup(userIds);
    }

    @BeforeAll
    public void setUp() {
        caseCommon = iso.user(firstName, lastName, password).getId();

        userIds.add(caseCommon);
    }

    @Test
    public void shouldLogin() {
        var result = userAuthorizeService
                .attemptAuthorize(
                        new UserAuthorizeRequest(getUsername(), password)
                ).block();

        Assertions.assertEquals(1, result.getUserRoles().size());
        Assertions.assertEquals(UserRoleEnum.USER.name(), result.getUserRoles().getFirst());
    }

    @Test
    public void invalidUsername() {
        Assertions.assertThrows(BusinessException.class,
                () -> userAuthorizeService
                        .attemptAuthorize(
                                new UserAuthorizeRequest(UUID.randomUUID()
                                        .toString(), password)
                        ).block());


    }

    @Test
    public void invalidPassword() {
        Assertions.assertThrows(BusinessException.class,
                () -> userAuthorizeService
                        .attemptAuthorize(
                                new UserAuthorizeRequest(getUsername(),
                                        password + password)
                        ).block());


    }





    private String getUsername() {
        String username = profileCreateService
                .usernameFormat(firstName, lastName).block();

        return username;
    }

    private String name() {
        return UUID.randomUUID().toString()
                .replace("-", "")
                .substring(8);
    }

}
