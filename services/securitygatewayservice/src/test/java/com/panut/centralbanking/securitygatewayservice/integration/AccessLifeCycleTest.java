package com.panut.centralbanking.securitygatewayservice.integration;

import com.panut.centralbanking.appcore.integrationtest.SeededDatabase;
import com.panut.centralbanking.appsecuritycore.signature.jwt.CoreClaims;
import com.panut.centralbanking.appsecuritycore.signature.secretkeys.HMACs;
import com.panut.centralbanking.securitygatewayservice.IntegrationDevTest;
import com.panut.centralbanking.securitygatewayservice.api.request.CreateAccessRequest;
import com.panut.centralbanking.securitygatewayservice.api.service.customer.CustomerServiceController;
import com.panut.centralbanking.securitygatewayservice.api.service.customer.request.GetCustomerIdFromUserIdRequest;
import com.panut.centralbanking.securitygatewayservice.application.access.implement.AccessSessionServiceImpl;
import com.panut.centralbanking.securitygatewayservice.cleanup.RepositoryCleanup;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.JwtService;
import com.panut.centralbanking.securitygatewayservice.infrastructure.jwt.property.SecurityProperty;
import com.panut.centralbanking.securitygatewayservice.testrepository.AccessSessionTestRepository;
import com.panut.centralbanking.securitygatewayservice.testrepository.RefreshSessionTestRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AccessLifeCycleTest implements IntegrationDevTest {
    @Autowired
    private AccessSessionServiceImpl service;

    @MockitoSpyBean
    private SecurityProperty property;

    @Autowired
    private AccessSessionTestRepository testRepository;

    @Autowired
    private RefreshSessionTestRepository refreshTestRepository;

    @Autowired
    private RepositoryCleanup cleanRepo;

    @MockitoSpyBean
    private CustomerServiceController customerServiceController;

    private String userId = SeededDatabase.ID_USER_1;

    private String testApiKey = "apiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKeyapiKey";

    private Claims toClaims(String token) {
        return Jwts.parser()
                .verifyWith(HMACs.stringToSecretKey(property.getApiKey()))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private CreateAccessRequest createAccessRequest() {
        return new CreateAccessRequest(userId,
                "username", List.of("a"));
    }

    @AfterAll
    public void cleanUp() {
        cleanRepo.hardCleanUp(userId);
    }

    private String customerId = SeededDatabase.ID_CUSTOMER_1;

    @Test
    public void shouldCreate() {
        doReturn(Mono.just(customerId))
                .when(customerServiceController)
                        .getCustomerIdFromUserId(any(GetCustomerIdFromUserIdRequest.class));

        doReturn(testApiKey)
                .when(property)
                .getApiKey();

        var request = createAccessRequest();

        var result = service
                .createAccess(request).block();
        var claims = toClaims(result.getJwtToken());
        var refreshClaims = toClaims(result.getRefreshToken());
        Assertions.assertNotNull(claims.getId());
        Assertions.assertNotNull(refreshClaims.getId());


        var access = testRepository.findById(claims.getId()).block();
        var refresh = refreshTestRepository.findById(refreshClaims.getId()).block();

        Assertions.assertNotNull(access, "access");
        Assertions.assertNotNull(refresh, "refresh");

        Assertions.assertTrue(access.getExpiresAt().isAfter(LocalDateTime.now()));
        Assertions.assertEquals(userId, access.getUserId());
        Assertions.assertEquals(access.getId(), refresh.getSessionId());
        Assertions.assertEquals(access.getUserId(), refresh.getUserId());

        var epoc = claims.getExpiration()
                        .toInstant().getEpochSecond();
        Assertions.assertTrue(epoc > Instant.now().getEpochSecond());


        Assertions.assertEquals(userId,
                claims.get(CoreClaims.USER_ID_CLAIM).toString());
        Assertions.assertEquals(request.getUsername(),
                claims.get(CoreClaims.USER_NAME_CLAIM).toString());
        Assertions.assertEquals(customerId,
                claims.get(CoreClaims.CUSTOMER_ID_CLAIM).toString());

        var authFromToken = claims.get(CoreClaims.USER_AUTHORITIES_CLAIM, List.class);
        Assertions.assertEquals(request.getUserRoles().size(),
                authFromToken.size());


    }
}
