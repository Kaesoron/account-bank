package ru.iteco.accountbank.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import ru.iteco.accountbank.model.ExternalInfo;
import ru.iteco.accountbank.model.annotation.CheckRequest;

@Slf4j
@Service
@Primary
public class ExternalInfoProcess implements Process {

    @Value("${id-not-process}")
    private Integer id;

    @CheckRequest
    @Override
    public boolean run(ExternalInfo externalInfo) {
        log.info("🔹 Запуск обработки ExternalInfo с id={}", externalInfo.getId());

        if (id.equals(externalInfo.getId())) {
            log.warn("🚫 Обработка запрещена для id={}", externalInfo.getId());
            throw new RuntimeException("External Info with id: " + externalInfo.getId() + " not process.");
        }
        log.info("Process with: {}", externalInfo);
        return true;
    }

}
