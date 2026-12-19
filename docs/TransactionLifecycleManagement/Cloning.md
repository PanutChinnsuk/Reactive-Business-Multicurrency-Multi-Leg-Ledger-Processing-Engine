# Cloning

### Old Design

> The old design does not have cloning implementation.

---

### New Design

Transaction cloning allows an existing transaction to be reproduced as a new transaction while preserving the original transaction's complete structure and information.

Cloning is primarily intended for uncommon recovery and reprocessing scenarios, particularly when an existing transaction has been halted, cancelled, or otherwise cannot proceed, but the same transaction needs to be initiated again. Rather than manually reconstructing the transaction and its associated information, cloning allows the original transaction to be reused as the basis for a new processing attempt.

The cloning process carries over the original transaction's details, including its financial information, transaction context, supplementary data, and associated profiles. This ensures that the cloned transaction remains structurally and contextually identical to its source.

However, cloning does not inherit the original transaction's processing progress or lifecycle state. Every cloned transaction starts from the initial `PENDING` state and proceeds through the normal transaction processing pipeline independently.

**Objectives**

- **Complete Information Preservation:** Replicates the original transaction's information, financial details, attached context, and associated profiles.
- **Independent Lifecycle:** Initializes the cloned transaction at `PENDING`, regardless of the original transaction's current status.
- **Independent Processing:** The cloned transaction undergoes its own authorization, validation, execution, and posting processes without inheriting the original transaction's processing results.
- **Original Transaction Preservation:** Cloning does not modify the source transaction or interfere with its existing lifecycle.

By separating transaction reproduction from transaction execution, cloning allows existing transaction structures to be reused without carrying over previous processing outcomes.

---

> **[To Table of Contents](../../README.md)**