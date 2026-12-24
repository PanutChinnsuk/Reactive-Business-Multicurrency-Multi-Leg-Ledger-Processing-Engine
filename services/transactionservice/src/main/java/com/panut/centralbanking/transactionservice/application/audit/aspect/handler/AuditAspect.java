package com.panut.centralbanking.transactionservice.application.audit.aspect.handler;

import com.panut.centralbanking.transactionservice.application.audit.AuditService;
import com.panut.centralbanking.transactionservice.application.audit.aspect.anno.AuditOperation;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@Aspect
@Order(1)
public class AuditAspect {
    private final AuditService auditService;

    public AuditAspect(AuditService auditService) {
        this.auditService = auditService;
    }

    @Around("@annotation(anno)")
    public Object auditAspect(ProceedingJoinPoint jp,
                        AuditOperation anno) throws Throwable {
        log.info("audit aspect, {}", anno.value());
        var mono = (Mono<?>) jp.proceed();

        return mono.doOnSuccess(
                any -> auditService.audit(anno.value()).subscribe()
        );
    }
}
