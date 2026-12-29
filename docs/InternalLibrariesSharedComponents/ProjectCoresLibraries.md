# Internal Libraries & Shared Components

The project maintains several internal libraries under the `cores` directory. These libraries centralize commonly used components, shared infrastructure, and cross cutting functionality across microservices.

The primary purpose is to avoid duplicating implementations, maintain consistent behavior between services, and provide reusable building blocks for application development.

## Structure

```text
cores/
├── appcore/
├── appcurrencycore/
├── appR2dbccore/
└── appsecuritycore/
```

## 1. appcore

`appcore` provides general purpose shared components used across the microservices. It contains common utilities, service communication components, shared identifiers, and standardized response structures.

**Main Components:**

- **Global Exception Handler:** Centralized exception handling for consistent error processing across services.
- **Common Utilities:** Small reusable utility methods, such as validating whether a list contains valid values or checking whether a map contains valid entries.
- **WebClient Components:** Reusable WebClient implementations that simplify communication with other microservices and reduce repetitive service to service communication code.
- **Service Registry / Service Mapping:** A centralized class containing service mappings and their corresponding identifiers, avoiding the need to repeatedly define service names and internal identifiers across individual services.
- **Global Response Data:** A common response data class used to standardize responses for user related requests and actions across services.

The objective of `appcore` is to provide common application level functionality without requiring individual microservices to repeatedly implement the same foundational components.

---

## 2. appcurrencycore

`appcurrencycore` centralizes currency related definitions and shared currency information used throughout the system.

**Main Responsibilities:**

- **Currency Definitions:** Provides the supported currencies and their related info.
- **Base Currency:** Centralizes the system's base currency.
- **Shared Currency Information:** Makes currency consistently accessible across microservices.

This module ensures that individual services use a common source of currency definitions instead of maintaining their own currency configurations and definitions.

---

## 3. appR2dbccore

`appR2dbccore` provides shared database persistence components and utilities for services using R2DBC.

It centralizes reusable database related implementations to simplify persistence operations and maintain consistency across services.

**Main Components:**

- **Shared Persistence Classes:** Common database persistence components that can be reused by individual microservices.
- **Default Flyway Configuration:** Provides a shared Flyway configuration to standardize database migration setup.
- **Multi Row Insert Builder:** Components that simplify the construction of multi row INSERT statements, reducing repetitive SQL construction when inserting multiple records.
- **Multi Row Update Builder:** Components that assist in constructing multi row UPDATE statements.
- **JSON Helper:** A small and simple reusable serialization and deserialization functionality for converting objects to JSON and JSON back into objects.
- **Entity List Mapper:** A small and simple convert helper for list of objects into a `Map<K, V>` based on specified keys and values, for efficient lookups instead of repeatedly searching through the original list.

The objective of `appR2dbccore` is to reduce repetitive database implementation work while providing reusable persistence utilities for high volume database operations.

---

## 4. appsecuritycore

`appsecuritycore` centralizes security related functionality and provides reusable security infrastructure for authentication, authorization, and internal service communication.

It contains both user facing security components and service to service security features.

**Main Components:**

- **User JWT Authorization Filter:** Handles JWT based authorization for incoming user requests.
- **Service Signature:** Provides service signature features for identifying and validating internal service communication.
- **Service Authorization Filter:** Handles authorization of incoming requests originating from other internal services.
- **JWT Handler Classes:** Provides reusable JWT related handling and processing components.
- **AOP Aspects:** Centralizes aspect oriented security logic to apply security checks without repeatedly implementing the same logic in individual services.
- **Security Annotations:** Provide annotations for the aspects.
- **Validation Auto-Configuration:** Automatically configures shared security validation components, making them available to individual services without requiring a lot of manual configuration.

The objective of `appsecuritycore` is to centralize security enforcement and provide consistent authentication and authorization features across the microservice architecture, including both user to service and service to service communication.

---

## Design

These internal libraries follow a shared design principle: **implement common functionality once and make it reusable across the entire microservice architecture.**

Rather than allowing each microservice to maintain its own implementation of common utilities, database operations, currency definitions, or security features, these responsibilities are centralized into dedicated internal libraries.

---

Maintaining shared libraries introduces an additional responsibility of managing library versions and compatibility across services. However, the intention is not to eliminate every instance of duplicated code or force every common implementation into a shared library. Instead, it is to reduce unnecessary repetition, avoid repeatedly solving the same problems, and make cross service maintenance less of a headache. Having an extra layer to maintain is a worthwhile exchange for making the overall development and maintenance process more manageable.

This provides several benefits:

- **Reduced Code Duplication:** Common implementations are maintained in one place.
- **Consistency:** Shared behavior and configurations remain consistent across services.
- **Maintainability:** Improvements and fixes to shared components can benefit multiple services.
- **Development Efficiency:** Individual services can focus on their business responsibilities instead of repeatedly implementing infrastructure level functionality.
- **Standardization:** Common conventions for service communication, persistence, security, and application level operations.

---

> **[To Table of Contents](../../README.md)**