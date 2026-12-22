# Service Identity Management

Service identities and their inter-service authorization requirements are defined independently within each microservice's configuration. Each service maintains the handshake credentials of other services it intends to communicate with, alongside the authorities and additional security parameters required to establish authorized communication.

When a service needs to access another service, it must explicitly configure a `ServiceSignatureConfig` for the target service. This configuration defines the security context, the specific service authorities the calling service is permitted to exercise, an optional signature name, signature renewal intervals, and the shared handshake secret associated with the target service.

The implementation consists of three main components:

- **ServiceSignatureConfig:** A configuration bean containing the parameters required to establish a service signature, including the target service's handshake key, an optional name for identification and logging, authorized service authorities, and the identity renewal interval.
- **ServiceSignature:** The primary component responsible for managing the current service identity. It generates and rotates service signatures according to the configured renewal interval, preventing the same identity from being continuously reused and providing regularly renewed authentication credentials for outgoing service requests.
- **ServiceSignatureConfigSecurityContext:** A configurable startup context passed into the signature configuration to identify the environment in which the service signature is being initialized. The current implementation supports two setup modes: `TEST`, intended for testing environments, and `DEFAULT`, intended for production. The context based design also allows additional setup modes and configuration behavior to be introduced as the implementation evolves.

Once configured, the resulting `ServiceSignature` is used to construct a dedicated `ServiceSignatureWebClient`, allowing outgoing requests to carry the generated service signature required by the receiving service for authentication and authorization.

For example, an Account Service configuring its signature for communication with another internal service can define the following:

```java
@Bean
public ServiceSignatureConfig accountServiceSignatureConfig(
        ServiceSignatureConfigSecurityContext context
) {
    return ServiceSignatureConfig.builder()
            .ServiceSignatureConfigSecurityContext(context)
            .serviceAuthorities(
                    AccountService.ACCOUNTS_STATE_VERIFY_METHOD,
                    AccountService.ACCOUNTS_INFO_FOR_TRANSACTION_METHOD,
                    AccountService.GET_PROCESSED_BALANCE_CHANGE_EVENT_METHOD,
                    AccountService.LOOKUP_OVERDRAFTS_METHOD
            )
            .optionalName("ACCOUNT SERVICE SIGNATURE")
            .renewMinutes(1)
            .betweenServicesSecretKey(property.getAccountServiceKey())
            .build();
}

@Bean
public ServiceSignature accountServiceSignature(
        ServiceSignatureConfig accountServiceSignatureConfig
) {
    return new ServiceSignature(accountServiceSignatureConfig);
}

@Bean
public WebClient accountServiceWebClient(
        ServiceSignature accountServiceSignature,
        WebClient.Builder builder
) {
    return new ServiceSignatureWebClient(
            accountServiceSignature, builder
    ).create();
}
```

This approach makes service to service access explicit at the configuration level. Rather than granting unrestricted internal access, each outbound service signature is configured with the specific authorities required for its intended communication. The receiving service independently defines and enforces which service identities, handshake credentials, and authorities it accepts.

---

> **[To Table of Contents](../../README.md)**