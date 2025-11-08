package ru.iteco.accountbank.aspect;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import ru.iteco.accountbank.model.annotation.InjectRandom;

import javax.annotation.PostConstruct;
import java.lang.reflect.Field;
import java.util.Random;

@Slf4j
@Component
public class InjectRandomAspect {

    @Autowired
    private ApplicationContext applicationContext;

    private final Random random = new Random();

    @PostConstruct
    public void injectRandomValues() {
        String[] beanNames = applicationContext.getBeanDefinitionNames();
        for (String beanName : beanNames) {
            Object bean = applicationContext.getBean(beanName);
            Field[] fields = bean.getClass().getDeclaredFields();
            for (Field field : fields) {
                if (field.isAnnotationPresent(InjectRandom.class)) {
                    InjectRandom annotation = field.getAnnotation(InjectRandom.class);
                    int value = annotation.min() + random.nextInt(annotation.max() - annotation.min() + 1);
                    try {
                        field.setAccessible(true);
                        field.set(bean, value);
                        log.info("Injected random value {} into {}.{}", value, bean.getClass().getSimpleName(), field.getName());
                    } catch (IllegalAccessException e) {
                        log.error("Failed to inject random value", e);
                    }
                }
            }
        }
    }
}
