package ru.iteco.accountbank.aspect;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.util.SerializationUtils;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import java.util.Base64;

@Slf4j
@Aspect
@Component
public class EncryptResultAspect {

    @Around("@annotation(ru.iteco.accountbank.model.annotation.EncryptResult)")
    @SneakyThrows
    public Object encryptResult(ProceedingJoinPoint joinPoint) {
        log.info("Executing method: {}", joinPoint.getSignature().toShortString());
        Object result = joinPoint.proceed();

        log.info("Encrypting result of method: {}", joinPoint.getSignature().toShortString());
        return encrypt(result);
    }

    @SneakyThrows
    private Object encrypt(Object value) {
        Cipher cipher = Cipher.getInstance("AES");
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(128);
        cipher.init(Cipher.ENCRYPT_MODE, keyGenerator.generateKey());
        byte[] encrypted = cipher.doFinal(SerializationUtils.serialize(value));
        return Base64.getEncoder().encodeToString(encrypted);
    }
}
