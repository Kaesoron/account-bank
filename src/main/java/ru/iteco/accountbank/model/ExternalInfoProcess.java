package ru.iteco.accountbank.model;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@Lazy
public class ExternalInfoProcess implements Process {

    @Value("${id-not-process:3}")
    private Integer idNotProcess;

    @Override
    public boolean run(ExternalInfo externalInfo) {
        System.out.println("[PROCESS] Running ExternalInfoProcess with: " + externalInfo);
        if (externalInfo.getId().equals(idNotProcess)) {
            System.out.println("[PROCESS] Skip id=" + idNotProcess);
            return false;
        }
        System.out.println("[PROCESS] Processed id=" + externalInfo.getId());
        return true;
    }
}
