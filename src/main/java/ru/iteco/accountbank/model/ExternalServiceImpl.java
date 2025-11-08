package ru.iteco.accountbank.model;

import org.springframework.stereotype.Service;
import ru.iteco.accountbank.model.annotation.CacheResult;

import javax.annotation.PreDestroy;
import java.util.HashMap;
import java.util.Map;

@Service
public class ExternalServiceImpl implements ExternalService {
    private final Map<Integer, ExternalInfo> dataMap = new HashMap<>();

    public ExternalServiceImpl() {
        System.out.println("[INIT] Filling test data...");
        dataMap.put(1, new ExternalInfo(1, null));
        dataMap.put(2, new ExternalInfo(2, "hasInfo"));
        dataMap.put(3, new ExternalInfo(3, "info"));
        dataMap.put(4, new ExternalInfo(4, "information"));
    }

    @Override
    @CacheResult
    public ExternalInfo getExternalInfo(Integer id) {
        System.out.println("[CALL] getExternalInfo(" + id + ")");
        return dataMap.get(id);
    }

    @PreDestroy
    public void onDestroy() {
        System.out.println("[DESTROY] Clearing dataMap...");
        dataMap.clear();
    }
}
