# Transaction Processing Pipelines

The transaction processing architecture is designed around multiple dedicated pipelines, each serving its own purpose within the overall transaction processing workflow. Rather than directly processing financial operations through a simple request to transfer flow, the system separates transaction processing into distinct stages and specialized workflows.

Each outer pipeline is responsible for its own processing requirements and the respective types of data required to construct a transaction. These data inputs are consolidated into a single compacted data representation, which is subsequently passed into the internal pipelines for processing. This approach establishes a consistent processing structure while allowing individual transaction workflows to retain their own specific data requirements.

The pipeline oriented architecture is intended to support long term scalability and maintainability by establishing clear boundaries between processing responsibilities. By consolidating the required data before entering the internal processing stages, the system avoids scattering transaction specific data handling and processing logic across multiple components. This allows internal pipelines to operate on a unified data representation rather than requiring each processing component to independently handle the various data inputs associated with different transaction workflows.

Furthermore, this structure provides flexibility in extending the transaction processing system. Additional transaction types and processing requirements can be introduced through their respective outer pipelines while continuing to utilize the existing internal processing structure where applicable. This allows the system to accommodate increasingly complex financial operations without unnecessarily duplicating internal processing logic or fundamentally restructuring the entire transaction processing architecture.

Intended design:

<img src="../../draws/img/pipeline/processingpipeline.jpg" width="1450">
