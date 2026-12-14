# Validation Pipeline

### Old Design

> The old design does not have a dedicated Validation Pipeline.

---

### New Design

The Validation Pipeline is responsible for enforcing transaction balance and ensuring that the registered transaction data satisfies the required accounting conditions before proceeding to subsequent internal processing stages.

Using the finalized data structure produced by the Registration Pipeline, the validation process examines the transaction's ledger sides to ensure that debit and credit amounts remain balanced. This enforces the fundamental accounting requirement that every transaction maintains an equal relationship between its debit and credit entries.

Upon successful validation, the validated registered data is passed inward to the subsequent internal pipelines for further processing. By establishing a dedicated validation stage, the system ensures that transaction processing operates on data that has already satisfied its required accounting balance conditions, reducing the possibility of unbalanced ledger entries propagating into later stages.

Simply as:

<img src="../../draws/img/pipeline/validationpipeline.jpg" width="1150">

---

> **[To Table of Contents](../../README.md)**