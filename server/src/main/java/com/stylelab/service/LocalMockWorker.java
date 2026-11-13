package com.stylelab.service;

import com.stylelab.mapper.BusinessMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class LocalMockWorker {
    private final BusinessMapper mapper;
    @Value("${stylelab.worker.mock-enabled:true}") private boolean enabled;
    public LocalMockWorker(BusinessMapper mapper){this.mapper=mapper;}
    @Scheduled(fixedDelay=2000,initialDelay=2500)
    public void process(){if(!enabled)return;String id=mapper.findWaitingTaskId();if(id==null||mapper.claimTask(id,"local-mock",LocalDateTime.now().plusMinutes(5)) == 0)return;var task=mapper.findTaskForWorker(id);mapper.completeTask(id,"local-mock",task.contentImageId());}
}
