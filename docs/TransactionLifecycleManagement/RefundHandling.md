# Refund Processing

### Old Design

In the previous design, refund handling was done directly into transaction line creation. The Transaction Service determined whether a refund was necessary while constructing the ledger entries, including the corresponding refund movements as part of the original transaction.

The previous implementation handled the following situations:

- **Overdraft Overpayment:** When a customer repaid an overdraft, the Transaction Service checked whether the requested repayment exceeded the actual outstanding overdraft amount. If an excess was detected, it included an additional refund account movement in the transaction lines to return the excess amount to the customer.

- **Transaction Reversal:** When a transaction is reversed, the funds previously transferred are returned through corresponding refund movements, restoring the affected account's funds.

- **Transaction Cancellation:** Cancellation retrieved the related transaction information, including overdraft related records. It then reverted the associated operations, including refund movements.

In this design, refund calculations and corresponding ledger entries were determined entirely within the Transaction Service during transaction line creation. The necessary refund movements were included directly in the transaction before its execution.

---

### New Design

Refund Processing handles the automatic return of funds when a fund movement results in an amount that must be returned to the originating account. Since every fund movement is tracked and recorded individually, refunds are handled through their own records rather than silently modifying previously 
Refund processing primarily occurs in the following situations:

- **Overdraft Overpayment:** During overdraft repayment, the collected amount may exceed the actual outstanding overdraft balance. When the Account Service detects an overpayment while applying the issued fund movements, it automatically initiates a refund for the excess amount, returning the difference to the account.

- **Transaction Reversal:** When a transaction is reversed, the funds previously transferred are returned through corresponding refund movements, restoring the affected account's funds.

- **Transaction Cancellation:** When a transaction is cancelled, the system evaluates all previously applied fund movements to determine the necessary refunds and compensations. This is not limited to reserved funds, it accounts for the actual movement of funds across accounts and their respective balances. For example, if 10 was deducted from an account and placed into reserve, but 2 was subsequently consumed from that reserve, cancellation requires two separate operations: returning the remaining 8 from reserve to the account balance and issuing an additional refund of 2 to compensate for the consumed amount.

This ensures that excess collections, reversed transactions, and cancelled transactions are handled automatically while preserving the individual records and traceability of every fund movement.

---

> **[To Table of Contents](../../README.md)**