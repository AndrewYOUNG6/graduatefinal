package com.stylelab.service;

import com.stylelab.mapper.BusinessMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class LocalMockWorker {
    private final BusinessMapper mapper;
    private final LocalImageStorageService storage;
    @Value("${stylelab.worker.mock-enabled:true}") private boolean enabled;
    public LocalMockWorker(BusinessMapper mapper,LocalImageStorageService storage){this.mapper=mapper;this.storage=storage;}
    @Scheduled(fixedDelay=2000,initialDelay=2500)
    public void process(){if(!enabled)return;String id=mapper.findWaitingTaskId();if(id==null||mapper.claimTask(id,"local-mock",LocalDateTime.now().plusMinutes(5)) == 0)return;var task=mapper.findTaskForWorker(id);try{String resultId=storage.copyAsResult(task.ownerId(),task.contentImageId());mapper.completeTask(id,"local-mock",resultId);}catch(Exception e){mapper.failTask(id,"local-mock","MOCK_RESULT_FAILED",String.valueOf(e.getMessage()));}}
}
