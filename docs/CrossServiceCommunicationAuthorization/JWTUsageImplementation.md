# JWT-Based Service Authentication

Once the `ServiceSignatureConfig` bean is passed into a `ServiceSignature` instance, the signature component constructs a JWT containing the identity and authorization related information defined by the configuration. This JWT serves as the service's authentication credential when communicating with other internal microservices.

The `ServiceSignature` also maintains a scheduled renewal mechanism that periodically generates a new JWT according to the configured `renewMinutes` interval. Each renewal produces an updated signature version, allowing service credentials to be continuously refreshed without requiring manual intervention or recreating the associated service configuration.

To establish authenticated communication, the resulting `ServiceSignature` must be supplied to a `ServiceSignatureWebClient`, which uses the configured signature and its corresponding handshake key to prepare outgoing requests for authentication by the target service. Once constructed, the WebClient is ready to communicate using the identity and authorities represented by that particular signature.

An important aspect of this implementation is that a single microservice can maintain multiple independent `ServiceSignature` instances, each configured with different authorities, handshake credentials, renewal intervals, and optional identifying names. This allows the same originating service to establish different authorization contexts depending on the target service and the operations it needs to perform, rather than relying on a single unrestricted service identity for all internal communication.

Simply as:

<img src="../../draws/img/appsec/jwtimpl.jpg" width="800">

---

> **[To Table of Contents](../../README.md)**