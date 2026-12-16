package com.panut.centralbanking.appsecuritycore.autoconfig;

import com.panut.centralbanking.appsecuritycore.operationsecurity.aspect.handler.ValidateMatchedOperationKeyExpectsMonoAspect;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@Slf4j
public class OperationKeyAspectClassAutoConfiguration {


    @Bean
    public ValidateMatchedOperationKeyExpectsMonoAspect
    validateMatchedOperationKeyExpectsMonoAspect() {
        log.info("ValidateMatchedOperationKeyExpectsMonoAspect loaded");
        return new ValidateMatchedOperationKeyExpectsMonoAspect();
    }
}
