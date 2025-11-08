package ru.iteco.accountbank;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import ru.iteco.accountbank.model.ExternalService;
import ru.iteco.accountbank.model.ExternalServiceImpl;
import ru.iteco.accountbank.model.Flow;
import ru.iteco.accountbank.model.cache.CacheProxy;

@SpringBootApplication
public class AccountBankApplication {

    public static void main(String[] args) {

        ApplicationContext ctx = SpringApplication.run(AccountBankApplication.class, args);

        // оборачиваем ExternalServiceImpl в прокси для кеша
        ExternalServiceImpl serviceImpl = ctx.getBean(ExternalServiceImpl.class);
        ExternalService proxyService = CacheProxy.create(serviceImpl);

        // вручную заменяем бин Flow на использование прокси
        Flow flow = new Flow(proxyService, ctx.getBean(ru.iteco.accountbank.model.Process.class));

        flow.run(1);
        flow.run(2);
        flow.run(2);
        flow.run(3);
        flow.run(4);

        SpringApplication.exit(ctx);
    }

}
