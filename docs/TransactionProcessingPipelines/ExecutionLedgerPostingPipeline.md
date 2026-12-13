## Execution & Ledger Posting Pipelines

### Old Design

The old version's implementation followed a more immediate transaction execution approach, where transaction state acceptance and account balance modifications were handled directly within the Transaction Service. Upon receiving a transaction request, the service proceeded with the required transaction preparation and associated balance changes without relying on a separate record based coordination flows between services.

Transaction state progression was closely coupled with the execution process itself, where the transaction could be accepted immediately as the service handled its corresponding account modifications. This approach provided a more direct processing flow, allowing transaction preparation and balance changes to occur within the same execution path rather than being coordinated through independently tracked records.

While this approach was sufficient for simpler financial operations, the direct relationship between transaction execution and account modification provided less separation between processing responsibilities. As transaction workflows became more complex, the absence of independently tracked balance change records limited the flexibility of coordinating and managing the progression of individual account modifications.

Life Cycle simply as:

<img src="../../draws/img/pipeline/executionold.jpg" width="1150">

---

### New Design

The execution and ledger posting process is designed to avoid directly modifying account balances immediately upon transaction execution. Instead, when a transaction requires a balance change, the system generates a dedicated record containing the relevant information and processing state associated with the requested account modification. These records serve as persistent representations of the intended balance changes, allowing the system to track their progression independently from the initial transaction request.

Example:

<img src="../../draws/img/pipeline/changepending.jpg" width="900">

Each record maintains its own processing state, indicating whether the required balance modification has been prepared, issued for processing, applied by the Account Service, or remains pending. This provides an explicit representation of the progress of individual account modifications, rather than relying solely on the execution flow of the originating transaction to determine whether the financial operation has been completed.

The Transaction Service and Account Service coordinate through a periodic exchange of these records. The Account Service periodically requests pending balance changes from the Transaction Service, allowing it to retrieve the issued modifications that require further processing. Upon receiving the corresponding records, the Account Service can proceed with the required account balance preparations or modifications according to the associated processing requirements.

Simply as:

<img src="../../draws/img/pipeline/transactionaccountservicerelationship.jpg" width="1150">

---

This interaction establishes a controlled flows for transferring balance change instructions between the two services. Instead of requiring the Transaction Service to directly invoke account modifications and immediately assume their completion, the system maintains a separate representation of each requested change. This allows the Account Service to independently retrieve and process the modifications while preserving the associated transaction context and processing state.

In the opposite direction, the Transaction Service periodically requests confirmation from the Account Service regarding balance changes that have already been applied or completed. The Account Service responds by returning only the corresponding records that have reached the required completion state. The Transaction Service then uses these confirmations to update the processing states of the associated balance change records, allowing the originating transaction to progress through its execution lifecycle.

Simply as:

<img src="../../draws/img/pipeline/transactionaccountservicerelationship2.jpg" width="1150">

---

The completion of a transaction is therefore dependent on the state of its associated balance change records. A transaction does not reach its final completion state while required account modifications remain pending or unresolved. This ensures that the overall transaction lifecycle reflects the actual progression of its associated financial operations rather than simply the successful initiation of the execution process.

By maintaining this separation between transaction execution and account balance modification, the architecture establishes a coordinated processing flows across service boundaries. The Transaction Service remains responsible for managing the transaction's overall execution progress, while the Account Service handles the application and confirmation of the required account changes. Each service maintains its own processing responsibilities while participating in the same transaction lifecycle.

This design provides a more structured approach to managing financial operations that involve multiple account modifications. It also establishes a foundation for handling pending operations, tracking processing progress, and coordinating completion across services without relying on immediate direct balance modification as the sole means of transaction execution.

Life Cycle simply as:

<img src="../../draws/img/pipeline/postingexecution.jpg" width="1150">

---

> **[To Table of Contents](../../README.md)**