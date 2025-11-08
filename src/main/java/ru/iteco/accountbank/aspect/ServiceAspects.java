package ru.iteco.accountbank.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.iteco.accountbank.model.ExternalInfo;
import ru.iteco.accountbank.model.annotation.CacheResult;
import ru.iteco.accountbank.model.annotation.CheckRequest;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Aspect
@Component
public class ServiceAspects {

    // --- Кеш для методов с @CacheResult ---
    private final Map<String, Map<ArgsKey, Object>> cache = new ConcurrentHashMap<>();

    @Around("@annotation(cacheResult)")
    public Object cacheMethod(ProceedingJoinPoint joinPoint, CacheResult cacheResult) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        ArgsKey key = new ArgsKey(joinPoint.getArgs());

        Map<ArgsKey, Object> methodCache = cache.computeIfAbsent(methodName, k -> new ConcurrentHashMap<>());

        if (methodCache.containsKey(key)) {
            log.info("Cache hit: {} with args {}", methodName, Arrays.toString(joinPoint.getArgs()));
            return methodCache.get(key);
        }

        log.info("Cache miss: {}. Executing method...", methodName);
        Object result = joinPoint.proceed();
        methodCache.put(key, result);
        return result;
    }

    private static class ArgsKey {
        private final Object[] args;

        public ArgsKey(Object[] args) {
            this.args = args != null ? args : new Object[0];
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ArgsKey argsKey = (ArgsKey) o;
            return Arrays.deepEquals(args, argsKey.args);
        }

        @Override
        public int hashCode() {
            return Arrays.deepHashCode(args);
        }
    }

    // --- Проверка CheckRequest для ExternalInfo ---
    @Value("${id-not-process}")
    private Integer idNotProcess;

    @Around("@annotation(checkRequest)")
    public Object checkRequest(ProceedingJoinPoint joinPoint, CheckRequest checkRequest) throws Throwable {
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof ExternalInfo externalInfo) {
                log.info("Checking ExternalInfo id={}", externalInfo.getId());
                if (idNotProcess.equals(externalInfo.getId())) {
                    log.warn("ExternalInfo id={} is not allowed. Method will not be executed.", externalInfo.getId());
                    throw new RuntimeException("Request rejected: id=" + externalInfo.getId());
                }
            }
        }
        return joinPoint.proceed();
    }

    // --- Логирование всех методов сервиса ---
    @Around("within(com.example.service..*)")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        log.info("START method: {} with args {}", methodName, Arrays.toString(joinPoint.getArgs()));
        try {
            Object result = joinPoint.proceed();
            log.info("END method: {} with result {}", methodName, result);
            return result;
        } catch (Throwable ex) {
            log.error("ERROR in method: {}. Exception: {}", methodName, ex.getMessage(), ex);
            throw ex;
        }
    }
}
