# Immutable Ledger Entries

Ledger entries are treated as permanent financial records once recorded. Existing entries are not modified or deleted to accommodate subsequent financial operations. Instead, any operation that changes the financial outcome of a previously recorded transaction is represented through additional ledger entries.

Example, When a transaction requires reversal:

The system generates corresponding reversal entries rather than modifying or removing the original ledger entries. This preserves the original financial records while explicitly representing the subsequent financial movements, the reversal flow cannot proceed if its originated transaction has not yet been completed.

Simply as:

<img src="../../draws/img/ledger/immutableexample1.jpg" width="600">

Now its timeline become:

<img src="../../draws/img/ledger/immutableledgerexampletimeline1.jpg" width="600">

The original transaction and its ledger entries remain intact, allowing both the initial operation and its reversal to be independently examined and traced.

---

### Isolation From Existing Operations

Subsequent financial operations do not overwrite, modify, or interfere with ledger entries belonging to existing transactions. Reversals and other corrective operations are processed through their own transaction workflows, maintaining separation from the original transaction's processing.

This allows corrective operations to be initiated without requiring the original ledger records to be modified or existing transaction records to be rewritten. Historical financial records remain consistent regardless of subsequent operations performed against them.

---

### Historical Traceability

By preserving original ledger entries and recording subsequent changes as separate financial operations, the system maintains a continuous and traceable history of financial activity.

This provides visibility into:
- The original financial movements.
- Subsequent reversals and corrective operations.
- The relationship between original transactions and their subsequent operations.
- The resulting financial history without losing previously recorded information.

---

> **[To Table of Contents](../../README.md)**