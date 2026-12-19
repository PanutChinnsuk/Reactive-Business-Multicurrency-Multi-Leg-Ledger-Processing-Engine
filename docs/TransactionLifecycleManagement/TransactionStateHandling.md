# Transaction State Management

### Old Design

Unlike the current implementation, the previous model did not distinguish between initiating an operation and completing its associated processing. Authorization and posting were represented as direct state transitions, without dedicated intermediate processing states.

The previous implementation supported five transaction operations:

- **Authorization:** Moves a transaction from `PENDING` to `AUTHORIZED`.
- **Posting:** Moves an authorized transaction to `POSTED`, completing its processing.
- **Reversal:** Available exclusively for transactions that have already reached `POSTED`.
- **Termination:** Allows authorized personnel to terminate transactions, resulting in `FAILED`, `CANCELLED`, or `DECLINED`.
- **Expiration:** Automatically transitions transactions to `EXPIRED` when their configured expiration time is reached.

The previous transaction progression was straightforward:

`PENDING` → `AUTHORIZED` → `POSTED`


Reversal was restricted to completed transactions, termination was handled as an administrative operation. Expiration was independently managed through an automated time based scheduler.

---

### New Design

The current system defines the processing progression of financial transactions, including intermediate states, authorization, posting, and cancellation. Rather than treating transaction processing as a single operation, the system uses explicit state transitions to represent the progress of individual transactions and distinguish between requested operations and their completed outcomes.

**Transaction States**

The transaction status model consists of the following states:

| Status | Next State | Description |
|---|---|---|
| `PENDING` | `PENDING_AUTHORIZED` | Initial pending state before authorization processing. |
| `PENDING_AUTHORIZED` | `AUTHORIZED` | Authorization has been requested, and the system is processing the required preparations and balance changes. |
| `AUTHORIZED` | `PENDING_POSTED` | Authorization has completed, allowing the transaction to proceed toward posting. |
| `PENDING_POSTED` | `POSTED` | Final balance changes have been issued for processing. |
| `PENDING_CANCELLED` | `CANCELLED` | Cancellation has been requested and is awaiting completion. |
| `POSTED` | None | Transaction has completed posting. |
| `CANCELLED` | None | Transaction has completed cancellation. |
| `REVERSED` | None | Transaction has been reversed. |

**State Progression**

The normal transaction processing progression follows these transitions:

`PENDING` → `PENDING_AUTHORIZED` → `AUTHORIZED` → `PENDING_POSTED` → `POSTED`

Cancellation follows a separate progression:

`PENDING_CANCELLED` → `CANCELLED`

Intermediate states allow the system to distinguish between an operation being initiated and its completion. This is particularly important for authorization and posting, where the system must coordinate balance preparations and changes across services rather than treating the operation as an immediately completed action.

**Lifecycle Operation Applicability**

Transaction states do not exclusively determine whether a transaction can undergo further lifecycle management. Instead, individual operations maintain their own applicability rules.

- **Authorization:** Moves a transaction into `PENDING_AUTHORIZED`, initiating the preparation and balance change processes required for authorization.
- **Posting:** Moves a transaction into `PENDING_POSTED`, initiating the final balance change processing required to complete the transaction.
- **Cancellation:** Available for transactions that have not already entered a cancelled state. Cancellation follows its own pending and completed states.
- **Reversal:** Can be initiated across transaction processing stages, rather than being restricted to a single transaction state.
- **Cloning:** Available regardless of the source transaction's current status, allowing a new transaction to be created from an existing transaction.

**Intermediate State Handling**

The system also maintains a dedicated collection of event clearable statuses:

- `PENDING`
- `PENDING_AUTHORIZED`
- `PENDING_POSTED`
- `PENDING_CANCELLED`

These statuses identify transaction states eligible for the system's event clearing flows.

By separating processing progression from lifecycle operation applicability, the transaction state model allows authorization, posting, cancellation, reversal, and cloning to operate under their respective rules without unnecessarily restricting one another. This provides greater flexibility when handling transactions across different processing stages and exceptional scenarios.

---

> **[To Table of Contents](../../README.md)**