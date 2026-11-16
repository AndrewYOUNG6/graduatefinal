package com.stylelab.service;

import com.stylelab.mapper.BusinessMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ExpiredTaskRecovery {
    private final BusinessMapper mapper;
    @Value("${stylelab.worker.max-attempts:3}") private int maxAttempts;

    public ExpiredTaskRecovery(BusinessMapper mapper) { this.mapper = mapper; }

    @Scheduled(fixedDelayString = "${stylelab.worker.recovery-interval-ms:30000}", initialDelay = 15000)
    public void recover() {
        mapper.failExpiredTasks(maxAttempts);
        mapper.requeueExpiredTasks(maxAttempts);
    }
}
