package com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.register;

import com.panut.centralbanking.transactionservice.application.transactions.pipelines.creation.create.data.TransactionLineCreateData;
import lombok.Getter;
import lombok.NoArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;

@NoArgsConstructor
@Getter
class RegisterPipelineChain {
    private List<TransactionLineCreateData> lineData;






    public Mono<RegisterPipelineChain> lineData(List<TransactionLineCreateData> lineData) {
        return Mono.defer(() -> {
            this.lineData = lineData;
            return Mono.just(this);
        });
    }

}
