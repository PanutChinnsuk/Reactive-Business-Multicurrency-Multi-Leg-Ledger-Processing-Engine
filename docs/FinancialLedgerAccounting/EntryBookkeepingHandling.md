# Double-Entry Bookkeeping

The system represents financial movements through debit and credit ledger entries associated with the accounts participating in a transaction. Each transaction produces the necessary ledger entries to represent its financial impact, with the total debit and credit amounts maintained according to the applicable accounting rules.

### Debit and Credit Entries

Each ledger entry identifies the affected account, the transaction it belongs to, the currency, the amount, and whether the entry represents a debit or credit.

For a typical transfer between two asset accounts, the accounting representation would be:

| Account | Entry Type | Amount |
|---|---|---:|
| Source Account | Credit | CAD 1,000 |
| Destination Account | Debit | CAD 1,000 |

The system records both entries under the same transaction, preserving their relationship and allowing the financial movement to be traced back to its originating transaction.

---

### Transaction-to-Ledger Representation

Before a transaction can proceed into its actual lifecycle, the system constructs and validates its complete set of ledger entries. Every transaction must satisfy the double entry accounting requirements before being allowed to proceed, regardless of its transaction type, currency configuration, or processing topology.

This requirement applies consistently across:
- Same currency transfers.
- Foreign exchange transactions.
- Foreign exchange transactions involving multiple currency conversions.
- Multi-leg transactions involving multiple source and destination accounts.
- Complex combinations of the above operations.

The system does not resolve accounting discrepancies by arbitrarily modifying transaction amounts or distributing unexplained differences across existing entries. Instead, all ledger entries must accurately represent the intended financial movements derived from the original transaction amounts.

When the financial movements cannot be balanced solely through the participating customer accounts, additional internal accounts, such as clearing/collecting accounts, are includes into the accounting representation. These accounts provide the necessary counterpart entries to account for differences from currency conversions, intermediate financial movements, or other transaction specific accounting requirements.

This ensures that the original transaction amounts remain the source of truth, while every resulting ledger entry maintains an explicit accounting relationship with the other entries in the transaction.

---

### Ledger Balancing Before Lifecycle Execution

Ledger balancing is enforced to transaction lifecycle execution rather than being treated as a corrective operation after financial movements have been processed.

The transaction must have a complete and balanced ledger representation before it can proceed to subsequent lifecycle operations. If the generated entries fail accounting validation, the transaction cannot advance until the discrepancy has been properly resolved through the appropriate accounting entries.

This enforcement ensures that:

- No unbalanced transaction proceeds into its actual lifecycle.
- All financial movements are represented by explicit ledger entries.
- Internal accounts are used where necessary to represent otherwise unmatched financial movements.
- Original transaction amounts are preserved rather than adjusted to satisfy balancing requirements.
- The same accounting requirements apply to simple transfers, foreign exchange operations, and complex multi-leg transactions.

By enforcing these requirements at the transaction processing level, the system maintains accounting consistency across all supported transaction topologies.

---

> **[To Table of Contents](../../README.md)**