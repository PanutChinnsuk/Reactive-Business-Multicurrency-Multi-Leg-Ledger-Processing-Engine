# Financial Ledger & Accounting

This section covers the financial accounting foundation of the system, including customer account management, financial transaction representation, double entry bookkeeping, immutable ledger entries, and accounting invariants. Each customer can own and manage multiple financial accounts, supporting different currencies and financial operations across their accounts. The system also supports customer card based transactions, where cards can be associated with one or more accounts belonging to the respective customer, enabling financial operations through different transaction channels.

All ledger entries and transaction lines are permanently preserved and cannot be modified or deleted by subsequent operations. Corrections, reversals, cancellations, and refunds are handled through additional financial records rather than modifying historical entries. Combined with accounting invariant validation and balance management, the system maintains financial integrity, historical accuracy, and auditability throughout the transaction lifecycle.

The accounting model supports multiple account classifications, including assets, liabilities, expenses, revenues, and equity, while maintaining balanced debit and credit entries across financial operations.

Customer-Account Relationship simply as:

<img src="../../draws/img/accounting/accounting.jpg" width="800">


---

> **[To Table of Contents](../../README.md)**
