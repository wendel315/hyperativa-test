package com.hyperativa.cardapi.service;

import com.hyperativa.cardapi.entity.ApiLog;
import com.hyperativa.cardapi.repository.ApiLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoggingService {

    private final ApiLogRepository apiLogRepository;

    @Async
    public void logApiRequest(ApiLog apiLog) {
        try {
            apiLogRepository.save(apiLog);
            log.info("API Request logged - {} {} - Status: {} - User: {} - Time: {}ms",
                    apiLog.getMethod(),
                    apiLog.getEndpoint(),
                    apiLog.getStatusCode(),
                    apiLog.getUsername(),
                    apiLog.getExecutionTimeMs());
        } catch (Exception e) {
            log.error("Error saving API log", e);
        }
    }
}

