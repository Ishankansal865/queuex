package com.queuex.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class JobScheduler {

    private final JobProcessingService jobProcessingService;

    public JobScheduler(
            JobProcessingService jobProcessingService) {

        this.jobProcessingService = jobProcessingService;
    }

    @Scheduled(fixedDelay = 5000)
    public void scheduleJobs() {

        System.out.println("Checking for pending jobs...");

        jobProcessingService.processPendingJobs();
    }
}