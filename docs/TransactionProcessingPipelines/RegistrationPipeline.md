# Registration Pipeline

### Old Design

> The old design does not have a dedicated Registration Pipeline.

---

### New Design

The Registration Pipeline acts as a data compaction layer, responsible for consolidating the outputs of preceding pipelines into a finalized, standardized, and ready to use data structure before passing it into the internal processing pipelines.

The registration process follows a structured form registration approach, where each transaction type must provide its corresponding required data. These data are composed of both pre processed and post processed information, depending on the transaction requirements and the responsibilities of the preceding pipelines.

Pre processed data may originate from specialized pipelines, such as Foreign Exchange Transfer Pipelines, Transfer Pipelines, and other transaction specific processing stages. Each pipeline is responsible for supplying its required data before the registration process can be completed.

By consolidating these components into a single registered data structure, the Registration Pipeline establishes a consistent input contract for subsequent internal pipelines. This approach separates data preparation from internal transaction processing, reducing scattered data handling and providing a standardized foundation for further execution, validation, and transaction creation.

Simply as:

<img src="../../draws/img/pipeline/registerpipeline.jpg" width="1150">

---

> **[To Table of Contents](../../README.md)**