package ru.iteco.accountbank.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.iteco.accountbank.model.ExternalInfo;
import ru.iteco.accountbank.model.annotation.CheckRequest;

@Slf4j
@Aspect
@Component
public class CheckRequestAspect {

    @Value("${id-not-process}")
    private Integer id;

    @Around("@annotation(checkRequest)")
    public Object aroundCheckRequest(ProceedingJoinPoint pjp, CheckRequest checkRequest) throws Throwable {
        Object[] args = pjp.getArgs();
        for (Object arg : args) {
            if (arg instanceof ExternalInfo externalInfo) {
                log.info("Checking ExternalInfo with id={}", externalInfo.getId());
                if (id.equals(externalInfo.getId())) {
                    log.warn("Request rejected: id {} is not allowed", externalInfo.getId());
                    throw new RuntimeException("Request rejected: id=" + externalInfo.getId());
                }
            }
        }
        return pjp.proceed();
    }
}
