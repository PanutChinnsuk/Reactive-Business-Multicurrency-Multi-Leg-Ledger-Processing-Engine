![License](https://img.shields.io/badge/License-MIT-blue)
![Java](https://img.shields.io/badge/Java-21%2B-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring WebFlux](https://img.shields.io/badge/Spring_WebFlux-3498DB?style=flat-square&logo=spring&logoColor=white)
![CI](https://img.shields.io/badge/CI-brightgreen?style=flat-square&logo=githubactions&logoColor=white)


> **Prototype version used in this documentation: [Monolith Multicurrency Consumer Bank Transaction Processing Engine](https://github.com/PanutChinnsuk/Spring-boot-monolith-multicurrency-consumer-bank-transaction-processing-engine)**

---

A business oriented multicurrency ledger engine built around complex financial operations and authorized, controlled workflows. Covering multi-leg transaction processing, foreign exchange, account balance management, double-entry bookkeeping, ledger management, financial integrity, overdraft facilities, and comprehensive transaction lifecycle management.

The engine brings together the processing, accounting, and management of financial operations across multiple currencies and interconnected services, ensuring controlled fund movements, accounting consistency, and financial integrity.

### Designed for:

 - Business oriented financial record keeping or transaction management, where transactions require structured processing, authorization, tracking, and lifecycle management.

 - Financial record keeping and ledger accounting, maintaining traceable financial activities and consistent account records across business operations.

### Not designed for:

 - Consumer oriented banking models centered around immediate account to account balance transfers, where funds are moved directly between accounts without the need for structured transaction workflows.

### Problem It Solves:

- Financial systems that go beyond basic point to point transaction recording often require more sophisticated infrastructure to handle more financial operations, multi-leg fund records, currency conversions, authorization, accounting, and transaction lifecycle management. This project aims to address that gap by providing a base engine for processing and managing these operations while maintaining financial integrity and accounting consistency. 

### What it provides more:

- A non blocking processing architecture designed to support systems handling high transaction volumes and processing workloads.

- Balanced multi currency double entry ledger accounting across every supported transaction type and processing topology. Whether a transaction involves a simple one to one transfer, multi-leg fund movements, many to many currency conversions, mixed converted and non converted legs, or combinations of multiple currencies, every transaction must maintain balanced debit and credit entries on both sides of the accounting records. Ledger consistency is a mandatory invariant of transaction processing, not an optional accounting step.

- Automated multi currency handling, including currency validation, exchange rate resolution, conversion calculations, and multi currency transaction processing across every currencies.

- Instruction based multi-leg transaction processing, allowing flexible configuration of transaction timelines and multiple alternative processing topologies for complex multi-leg financial operations.

- Comprehensive ledger record keeping, automatically capturing and preserving transaction level accounting details, such as FX conversion directions, currency pairs, exchange rates applied, and associated debit/credit ledger movements for full trace and audit.

- Comprehensive transaction recovery lifecycle, supporting cancellations, reversals, and transaction cloning across all supported transaction topologies, leveraging preserved transaction level accounting details to ensure accurate fund adjustments, ledger consistency, and traceable recovery operations.

- Extensible transaction pipeline infrastructure, supporting customizable processing stages, execution flows, and business rules that can be adapted or extended without restructuring the entire transaction processing system.

- Institution authorized operations alongside customer initiated payments, with coordinated processing across interconnected services while maintaining consistent transaction states and accounting records.

- New, ongoing, or concurrent financial operations do not interfere with existing transaction workflows or compromise previously recorded ledger entries, regardless of their processing stage or execution level.

- Automated refund handling.

---

## Core Contents


1. [Current Topologies](docs/CurrentImplementation/CurrentTransferFeatures.md)
2. [Financial Transaction System](docs/FinancialTransactionSystem/TransactionSystemOverview.md)
   - [2.1 Transaction Types](docs/FinancialTransactionSystem/TransactionTypes.md)
   - [2.2 Same Currency Transfers](docs/FinancialTransactionSystem/SameCurrencyHandling.md)
   - [2.3 Foreign Exchange Operations](docs/FinancialTransactionSystem/ForeignExchangeHandling.md)
   - [2.4 Multi-Leg Transaction Processing](docs/FinancialTransactionSystem/MultiLegHandling.md)
   - [2.5 Transaction Flows & Execution](docs/FinancialTransactionSystem/ApprovalAndExecution.md)
3. [Transaction Processing Pipelines](docs/TransactionProcessingPipelines/PIpelinesOverview.md)
   - [3.1 Execution & Ledger Posting Pipelines](docs/TransactionProcessingPipelines/ExecutionLedgerPostingPipeline.md)
   - [3.2 Registration Pipeline](docs/TransactionProcessingPipelines/RegistrationPipeline.md)
   - [3.3 Validation Pipeline](docs/TransactionProcessingPipelines/ValidationPipeline.md)
   - [3.4 Transaction Creation Pipeline](docs/TransactionProcessingPipelines/TransactionCreationPipeline.md)
   - [3.5 Concurrency Control & Worker Coordination](docs/TransactionProcessingPipelines/ConcurrencyAndWorkers.md)
4. [Financial Ledger & Accounting](docs/FinancialLedgerAccounting/FinancialOverview.md)
   - [4.1 Double-Entry Bookkeeping](docs/FinancialLedgerAccounting/EntryBookkeepingHandling.md)
   - [4.2 Immutable Ledger Entries](docs/FinancialLedgerAccounting/LedgerEntries.md)
   - [4.3 Consistency](docs/FinancialLedgerAccounting/InvariantAndBalancingHandling.md)
5. [Transaction Lifecycle Management](docs/TransactionLifecycleManagement/LifecycleOverview.md)
   - [5.1 Transaction State Management](docs/TransactionLifecycleManagement/TransactionStateHandling.md)
   - [5.2 Cancellation & Reversal Operations](docs/TransactionLifecycleManagement/ReversalCancellationHandling.md)
   - [5.3 Cloning](docs/TransactionLifecycleManagement/Cloning.md)
   - [5.4 Refund Processing](docs/TransactionLifecycleManagement/RefundHandling.md)
   - [5.5 Overdraft & Balance Shortfall Management](docs/TransactionLifecycleManagement/OverdraftHandling.md)
6. [Customer & Account Registration Workflows](docs/CustomerCases/CustomerCaseOverview.md)
7. [Cross-Service Communication & Authorization](docs/CrossServiceCommunicationAuthorization/CrossServiceOverview.md)
   - [7.1 Service Identity Management](docs/CrossServiceCommunicationAuthorization/ServiceIndentityHandling.md)
   - [7.2 JWT-Based Service Authorization](docs/CrossServiceCommunicationAuthorization/JWTUsageImplementation.md)
   - [7.3 Controller-Level Access Enforcement](docs/CrossServiceCommunicationAuthorization/ControllerLevelAccessHandling.md)
   - [7.4 Optional Operation Key Validation](docs/CrossServiceCommunicationAuthorization/OperationKey.md)
8. [Data Handling & Database Optimization](docs/DataHandlingDatabaseOptimization/DataHandlingOverview.md)
   - [8.1 Database Design](docs/DataHandlingDatabaseOptimization/DatabaseDesign.md)
   - [8.2 Data Consistency & Integrity](docs/DataHandlingDatabaseOptimization/ConsistencyIntegrityHandling.md)
   - [8.3 Query Optimization](docs/DataHandlingDatabaseOptimization/Optimization.md)
   - [8.4 Failure Handling & Data Recovery](docs/DataHandlingDatabaseOptimization/FailureAndRecoveryHandling.md)
9. [Internal Libraries & Shared Components](docs/InternalLibrariesSharedComponents/ProjectCoresLibraries.md)
10. [Core Technology Stack](docs/TechnologyStack/TechnologyStacks.md)
11. [Project Structure](docs/ProjectStructure/ProjectStructure.md)
12. [Installation & Local Development](docs/InstallationLocalDevelopment/LocalDevelopmentOverview.md)
13. [References & Technical Documentation](docs/ReferencesTechnicalDocumentation/ExtraReferences.md)

---




