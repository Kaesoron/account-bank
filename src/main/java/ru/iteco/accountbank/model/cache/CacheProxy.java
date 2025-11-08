package ru.iteco.accountbank.model.cache;

import ru.iteco.accountbank.model.annotation.CacheResult;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CacheProxy implements InvocationHandler {

    private final Object target;
    private static final Map<String, Object> cache = new ConcurrentHashMap<>();

    private CacheProxy(Object target) {
        this.target = target;
    }

    @SuppressWarnings("unchecked")
    public static <T> T create(T target) {
        return (T) Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                target.getClass().getInterfaces(),
                new CacheProxy(target)
        );
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (method.isAnnotationPresent(CacheResult.class)) {
            String key = generateKey(target.getClass(), method, args);
            if (cache.containsKey(key)) {
                System.out.println("[CACHE HIT] " + key);
                return cache.get(key);
            } else {
                System.out.println("[CACHE MISS] " + key);
                Object result = method.invoke(target, args);
                cache.put(key, result);
                return result;
            }
        }
        return method.invoke(target, args);
    }

    private String generateKey(Class<?> clazz, Method method, Object[] args) {
        return clazz.getName() + "#" + method.getName() + "(" + Arrays.toString(args) + ")";
    }
}
