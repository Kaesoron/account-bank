package ru.iteco.accountbank.aspect;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;
import ru.iteco.accountbank.model.annotation.CacheResult;

import javax.annotation.PostConstruct;
import java.lang.reflect.Method;

@Slf4j
@Component
public class BeanValidationAspect {

    @Autowired
    private ApplicationContext applicationContext;

    @PostConstruct
    public void validateBeans() {
        String[] beanNames = applicationContext.getBeanDefinitionNames();
        ConfigurableListableBeanFactory beanFactory = ((ConfigurableApplicationContext) applicationContext).getBeanFactory();

        for (String beanName : beanNames) {
            Object bean = applicationContext.getBean(beanName);
            BeanDefinition beanDefinition = beanFactory.getBeanDefinition(beanName);

            // Проверяем scope
            if (BeanDefinition.SCOPE_PROTOTYPE.equals(beanDefinition.getScope())) {
                for (Method method : bean.getClass().getDeclaredMethods()) {
                    if (method.isAnnotationPresent(CacheResult.class)) {
                        log.warn("Prototype bean '{}' has method '{}' annotated @CacheResult", beanName, method.getName());
                    }
                }
            }
            log.info("Bean: {}", beanName);
        }
    }
}
