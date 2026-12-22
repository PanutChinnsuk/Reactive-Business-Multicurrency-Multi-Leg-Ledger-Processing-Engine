# Cross-Service Communication & Authorization

Applies the custom JWT based service to service authorization concept in [microservice-security-custom-jwt-implementation-concept](https://github.com/PanutChinnsuk/microservice-security-custom-jwt-implementation-concept), with its actual implementation integrated into the project's [appsecuritycore](https://github.com/PanutChinnsuk/Reactive-Business-Multicurrency-Multi-Leg-Ledger-Processing-Engine/tree/master/cores/appsecuritycore).

The implementation provides individual microservices with their own service identities and handshake credentials, allowing them to establish trusted communication and obtain service specific authorities when interacting with other internal services. This enables each receiving service to authenticate the originating service and enforce whether it possesses the required authority to access specific internal operations. Unlike user facing authentication and authorization, this flow is designed exclusively for machine to machine communication, without relying on end user identities, sessions, or permissions. It therefore establishes an additional authorization boundary beneath the HTTP access layer, restricting internal service operations to explicitly authenticated and authorized services.

For example, consider two communicating services:

| Authorization | Service A | Service B |
|---|---|---|
| Service identity | Service A | Service B |
| Handshake credential | A's handshake key | B's handshake key |
| Exposes | A's authorized internal endpoints | B's authorized internal endpoints |
| Required to access the other service | Must know B's handshake credentials and have access to B's permitted endpoints | Must know A's handshake credentials and have access to A's permitted endpoints |

**Example authorization scenarios:**

1. **B accessing A:** Service A defines which internal endpoints Service B is allowed to invoke and configures the required authorization credentials. Service B must possess A's recognized handshake credentials and the necessary authority to access those endpoints.
2. **A accessing B:** The same flow applies in reverse. Service B independently defines the endpoints accessible to Service A, and Service A must possess B's recognized handshake credentials and the required authority.

---

> **[To Table of Contents](../../README.md)**