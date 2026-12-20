# Overdraft & Balance Shortfall Management

Overdraft & Balance Shortfall Management handles situations where an account requires more funds than its available balance. Both designs support two primary ways of creating overdrafts:

- **Bank Initiated Overdraft:** Authorized bank users can explicitly issue overdrafts against an account, allowing the bank to issue overdrafts to customer accounts when necessary.

- **System Generated Overdraft:** During operations such as transaction reversals, rollbacks, or other processes that require previously deducted funds to be returned, the system may encounter insufficient account balances. When the required amount cannot be fully recovered, the system creates traceable overdraft records to represent the outstanding amount owed by the account.

This ensures that both manually issued overdrafts and automatically generated balance shortfalls are tracked through dedicated overdraft records, maintaining financial accountability and traceability.

In the current design, system generated overdrafts are less likely to occur because all fund movements and issued balance changes are handled through controlled execution and authorization processes. When another transaction occurs while a reversal or other balance restoration operation is pending, it can be reviewed or required to pass through the same authorization and approval cycle. This reduces the possibility of funds being spent or moved before the original operation has been fully resolved, minimizing unexpected balance shortfalls.

---

> **[To Table of Contents](../../README.md)**