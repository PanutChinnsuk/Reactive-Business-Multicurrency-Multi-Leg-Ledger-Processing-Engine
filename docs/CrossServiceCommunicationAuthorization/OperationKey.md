# Optional Operation Key Validation

`appsecuritycore` also provides an additional authorization mechanism through `@ValidateMatchedOperationKeyExpectsMono`. Unlike the previous authority based mechanism, this approach requires the controller method to receive an `OperationSecurityRequest` containing an explicitly supplied operation key.

The annotation defines the expected operation key against which the supplied request value is validated. This allows particularly sensitive operations to require an additional, explicitly provided authorization value beyond the ordinary service identity and authority checks. It is especially useful for high authority procedures where possession of a general service authority alone should not be sufficient to authorize execution.

For example, an authorized transaction creation operation can require a specific operation key as follows:

```java
@PostMapping("/internal")
@ValidateMatchedOperationKeyExpectsMono(operationKey = "default")
public Mono<ResponseEntity<CommonResult<TransactionCreationPipelineResult>>>
internal(
        @RequestBody @Valid final OperationSecurityRequest securityRequest,
        @RequestBody @Valid final InternalLinearTransferRequest r
) {
    return internalLinearTransactionService
            .linear(r, securityRequest)
            .map(this::wrapResponseEntity);
}
```

In this example, the operation requires the supplied `OperationSecurityRequest` to contain the expected `"default"` operation key. The validation mechanism checks the provided value against the key defined by the annotation before allowing the protected operation to proceed.

This provides an additional layer of operation specific authorization for procedures that require more explicit authorization than ordinary service authority, such as sensitive transaction execution and other high authority internal operations. The expected operation key can be defined independently for each protected controller method, allowing different operations to enforce different authorization requirements.

---

> **[To Table of Contents](../../README.md)**