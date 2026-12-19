# Cancellation & Reversal Operations

### Old Design

The old version's implementation handled reversal and cancellation through two distinct flows.

**Reversal**

Reversal generated a new transaction representing the counteraction of the original transaction. Once the reversal was initiated, the original transaction was immediately made immutable to further modifications or lifecycle operations, preventing additional operations from interfering with an already reversed transaction.

---

**Cancellation**

Unlike reversal, cancellation was handled as an intermediate operation that immediately performed the necessary financial adjustments or overdraft cancellations based on the original transaction's current status.

The cancellation flow evaluated the transaction's processing state to determine which balance adjustments had actually been applied:

- **AUTHORIZED:** At this stage, the debited account's funds had already been moved into its reserved balance. The system checked whether the reserved amount exactly matched the originally deducted amount. If the amounts matched, the reserved funds were released back to the account.
- **POSTED:** At this stage, all transaction lines had completed processing. The system refunded the full transaction amount to the affected accounts.

Cancellation also handled applicable overdraft obligations, ensuring that associated overdraft records were cancelled or adjusted according to the transaction's processing state.

This approach relied on the transaction's current status to determine the appropriate compensating action, rather than reconciling all processed balance changes across every affected account as implemented in the current design.

---

### New Design

The current system provides cancellation and reversal workflows designed to maintain financial accuracy across accounts, transaction dependencies, and ledger records. Both operations are supported across all transaction types, regardless of their processing complexity or transfer topology.

**Cancellation**

Cancellation restores the affected accounts to their respective financial states before the original transaction was processed. Rather than simply removing transaction records or assuming that all balance changes were successfully applied, the system retrieves the processed records and evaluates the actual balance changes applied to each affected account.

Based on the difference between the current account balances and their original states, the system determines the necessary compensating adjustments, either crediting or debiting the affected accounts accordingly.

Simply as:

<img src="../../draws/img/state/cancellation.jpg" width="1150">

This approach ensures that:
- All affected accounts are reconciled against their respective pre transaction balances.
- Partially processed transactions can be cancelled without assuming that every balance change was successfully applied.
- Accounts are restored according to their actual processed balance changes, rather than relying solely on the transaction's originally requested amounts.
- Financial consistency is maintained across all participating accounts, including those belonging to different transaction legs.

**Dependent Transaction Cancellation**

Cancellation also accounts for transaction dependencies. When a transaction is cancelled, its subsequent dependent transactions are also cancelled to prevent previously established financial operations from remaining valid after their originating transaction has been invalidated.

For example, if Transaction A is a subsequent of X which also have subsequents reversal represented by Transaction B, and C, cancelling Transaction A triggers the cancellation of Transaction B and C or its subsequent dependent transaction chain, leaving X unrelated to its before timeline.

<img src="../../draws/img/state/cancelled2.jpg" width="650">

This ensures that cancellation propagates throughout the affected transaction history rather than leaving dependent financial operations active.


---

**Reversal**

Reversal provides a flow for counteracting an existing transaction without modifying or removing its original ledger entries.

Unlike cancellation, reversal can be initiated at any transaction processing stage. However, its execution is deferred until the original transaction has completed, ensuring that reversal processing does not conflict with the original transaction's execution timeline or interfere with ongoing balance changes.

The reversal flow also supports repeated reversal operations (rarely), including reversing a previously reversed transaction. This allows transaction histories to be corrected through successive compensating operations without generating unintended balances, duplicate financial amounts, or invalid ledger entries.

For example, Foreign to Foreign transaction where Account A (Base Foreign) transfered x amount to Account B (Target), while Account A converts its original amount to the bank in bank's base currency so they can collect it.

<img src="../../draws/img/state/reversal.jpg" width="700">

Reversal derives its compensating balance movements directly from the original transaction's recorded movements rather than recalculating them. This preserves the original financial amounts and ensures that reversal operations remain consistent with the accounting effects of the transaction being reversed. <br>

On reversal would get:

<img src="../../draws/img/state/reversal2.jpg" width="700">

---

**Transaction Context Preservation**

When cancellation or reversal operations generate new transactions based on an existing transaction, the system also carries over the original transaction's additional information and attached context.

This ensures that newly generated transactions retain the relevant business context of their originating transactions rather than becoming isolated financial records.

By preserving this information, the system maintains consistency and traceability across related transaction histories, ensuring that supplementary transaction data remains available throughout subsequent lifecycle operations.

---

**Cross-Transaction-Type Support**

Both cancellation and reversal are implemented independently of individual transaction types and transfer topologies. Their underlying flows can accommodate different transaction structures, including same currency transfers, foreign exchange operations, and multi-leg transactions, without requiring separate lifecycle implementations for each transaction type.

---

> **[To Table of Contents](../../README.md)**