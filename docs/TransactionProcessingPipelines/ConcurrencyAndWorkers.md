# Concurrency Control & Worker Coordination

### Old Design

The old version's implementation relied solely on database level locking to manage concurrent operations involving Accounts and Transactions throughout their respective lifecycles.
Locking was used to prevent conflicting operations from modifying the same records, particularly during lifecycle management operations such as cancellation, reversal, refunds, and balance adjustments.



---

### New Design

The system introduces dedicated worker entities within individual services to centralize the execution of high stakes operations and reduce the risk of concurrent execution conflicts.

**Dedicated Service Workers**

Each service maintains its own dedicated worker entity, identified by a specific role. For example, the Transaction Service currently has a `TRANSACTION` worker responsible for coordinating operations that require controlled execution.
This design creates a centralized execution point for operations that could otherwise be triggered concurrently by multiple components. Rather than allowing individual components to independently execute these operations, they delegate execution through the corresponding service worker.

The worker architecture is designed to be extensible, allowing additional worker roles to be introduced as the system evolves and new coordination responsibilities emerge.

For example, high stakes operation that have conflicts will go through this coordinated worker:

<img src="../../draws/img/worker/actionworker.jpg" width="600">

However, low stakes operation such as creating a fresh new transaction, will not called to any important workers to prevent unnecessary reliance or waiting queues.

---

**Scheduled Worker Coordination**

For automated operations involving cross service coordination, such as the scheduled interaction between the Transaction Service and Account Service, the system uses a scheduler with configurable execution offsets.
The scheduler supports an adjustable scheduling offset to stagger execution across multiple service instances. This helps reduce the likelihood of multiple instances initiating the same scheduled coordination process.

Simply as: 

<img src="../../draws/img/worker/schedulerinstance.jpg" width="600">

This approach provides additional control over automated execution timing, particularly in distributed deployments where multiple instances of the same service may be running.

---

**Idempotent Operation Execution**

The Transaction Service restricts direct access to its transfer operations to authorized callers. Under normal business workflows, transfer requests are initiated through the Payment Service rather than calling the Transaction Service directly.
The Payment Service uses the Outbox Pattern to persist incoming requests before processing them asynchronously. Idempotency handling is used into this workflow to prevent duplicate requests from producing duplicate transfer operations.

Additionally, worker coordinated operations follow the same principle, ensuring that repeated execution attempts do not unintentionally produce duplicate financial effects.

Example for users/customers cycle of Payment Service:

<img src="../../draws/img/worker/idempotency2.jpg" width="400">

and finally, Payment Service to Transaction Service:

<img src="../../draws/img/worker/idempotency3.jpg" width="400">

---

**Design Objectives**
- Centralize high stakes operation execution through dedicated service workers.
- Reduce concurrent execution conflicts between independently triggered operations.
- Creates role based worker responsibilities within each service.
- Support extensible worker roles for future coordination requirements.
- Stagger scheduled execution across multiple service instances using configurable offsets.
- Ensure idempotent execution to prevent duplicate operation effects.

---

> **[To Table of Contents](../../README.md)**