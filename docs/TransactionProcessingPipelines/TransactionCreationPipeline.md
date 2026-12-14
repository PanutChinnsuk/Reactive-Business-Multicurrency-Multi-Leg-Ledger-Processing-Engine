# Transaction Creation Pipeline

### Old Design

In the old version's design, transaction creation and validation were handled together within the same processing stage. Transaction models and their associated ledger lines were constructed alongside accounting balance/ledger checks, allowing transaction data to be prepared and validated within a single, streamlined flow. This approach kept the creation and validation logic closely aligned, without requiring separate pipeline stages for each responsibility.

Simply as:

<img src="../../draws/img/pipeline/oldcreationpipeline.jpg" width="1150">

---

### New Design

The Transaction Creation Pipeline serves as the primary persistence stage within the transaction processing architecture. It is responsible for constructing and persisting transaction models and their associated transaction lines by consuming the previously validated and registered data from the Validation Pipeline.

Beyond the creation of transaction records and ledger related models, this pipeline also accepts additional transaction context required to represent the transaction's structure. This includes identifying whether a transaction involves multiple FX operations, multiple FX directions, multiple FX currencies, or reversal related operations.

By using the validated registered data, the pipeline ensures that transaction creation is based on previously established accounting conditions and standardized data structures. The resulting persisted transaction models provide the necessary information for subsequent execution, ledger posting, and transaction lifecycle management.

This separation creates a dedicated persistence stage, allowing transaction model construction, contextual information handling, and database interactions to remain isolated from the preceding registration and validation processes.

Simply as:

<img src="../../draws/img/pipeline/creationpipeline.jpg" width="1150">

---

> **[To Table of Contents](../../README.md)**