# Controller-Level Access Enforcement

The `appsecuritycore` library provides an Aspect based authority validation, supported by two annotations designed for reactive controller methods: `@ServiceHasAuthorityExpectsMono` and `@ServiceHasAuthorityExpectsFlux`. These annotations allow individual endpoints to declare the specific service authority required to invoke them, with support for both `Mono` and `Flux` return types.

Before the Aspect performs authorization, a security filter determines whether the incoming request originates from an authenticated end user or an authenticated internal service. Requests originating from user authentication are assigned an empty service authority context, ensuring that user authentication alone cannot satisfy service to service authorization requirements. Conversely, authenticated service requests have their signature information and associated authorities extracted and populated into the security context, making them available for Aspect validation.

When an annotated method is invoked, the corresponding Aspect checks whether the current security context contains the authority declared by the annotation. If the required authority is absent, the invocation is rejected with an unauthorized response. This ensures that access to protected internal endpoints depends on the authenticated calling service possessing the explicitly required authority, rather than merely having access to the HTTP endpoint.

For example, an Account Service endpoint can require a specific authority using the following implementation:

```java
@ServiceHasAuthorityExpectsMono(
        AccountService.GET_PROCESSED_BALANCE_CHANGE_EVENT_METHOD
)
@PostMapping(
        AccountService.GET_PROCESSED_BALANCE_CHANGE_EVENT_METHOD
)
public Mono<Set<String>> getAppliable(
        @RequestBody @Valid GetProcessedBalanceEventIdsRequest r
) {
    return processedBalanceChangeEventService
            .getAppliable(r.getPendingEventIds());
}
```

In this example, the endpoint requires the calling service to possess the `GET_PROCESSED_BALANCE_CHANGE_EVENT_METHOD` authority. Requests without that authority are rejected before the protected operation can proceed.

Currently, each annotation accepts a single required authority. However, the implementation is structured in a way that makes extending the validation mechanism to support multiple required authorities straightforward and easy.

---

> **[To Table of Contents](../../README.md)**