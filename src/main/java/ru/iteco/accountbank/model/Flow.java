package ru.iteco.accountbank.model;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
public class Flow {

    private final ExternalService externalService;
    private final Process externalInfoProcess;

    @Autowired
    public Flow(ExternalService externalService, @Lazy Process externalInfoProcess) {
        this.externalService = externalService;
        this.externalInfoProcess = externalInfoProcess;
    }

    public void run(Integer id) {
        System.out.println("===== FLOW RUN id=" + id + " =====");
        ExternalInfo info = externalService.getExternalInfo(id);
        if (info.getInfo() != null) {
            externalInfoProcess.run(info);
        } else {
            System.out.println("[FLOW] info == null, class=" + externalInfoProcess.getClass().getName());
        }
    }
}