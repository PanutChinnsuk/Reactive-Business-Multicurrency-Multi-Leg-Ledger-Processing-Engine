# Project Structure

The repository is organized into the following directories.

```text
central-banking/
├── cores/       # Shared internal libraries and components
├── docs/        # Written project documentation
├── draws/       # Architectural and workflow diagrams
├── k8s/         # Kubernetes configurations and deployment resources
└── services/    # Individual microservices
```

- **cores:** Shared libraries and reusable components consumed across microservices.
- **services:** Individual microservices containing their respective business logic and application implementations.
- **docs & draws:** Documentation and visual diagrams exclusively for project documentation purposes.
- **k8s:** Kubernetes deployment and infrastructure configurations.

---

> **[To Table of Contents](../../README.md)**