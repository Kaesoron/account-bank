package ru.iteco.accountbank.aspect;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import ru.iteco.accountbank.model.annotation.CacheResult;

@Slf4j
@Aspect
@Component
public class CacheResultAspect {

    private final Map<String, Map<ArgsKey, Object>> cache = new ConcurrentHashMap<>();

    @Around("@annotation(cacheResult)")
    public Object cacheMethod(ProceedingJoinPoint joinPoint, CacheResult cacheResult) throws Throwable {
        String methodName = joinPoint.getSignature().toShortString();
        ArgsKey key = new ArgsKey(joinPoint.getArgs());

        Map<ArgsKey, Object> methodCache = cache.computeIfAbsent(methodName, k -> new ConcurrentHashMap<>());

        if (methodCache.containsKey(key)) {
            log.info("Returning cached result for method: {} with args: {}", methodName, Arrays.toString(joinPoint.getArgs()));
            return methodCache.get(key);
        }

        log.info("Calling method and caching result: {} with args: {}", methodName, Arrays.toString(joinPoint.getArgs()));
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
}
