package com.queuex.service;

import com.queuex.repository.JobRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobRecoveryService {

    private final JobRepository jobRepository;
    private final JobStatusService jobStatusService;

    public JobRecoveryService(
            JobRepository jobRepository,
            JobStatusService jobStatusService) {

        this.jobRepository = jobRepository;
        this.jobStatusService = jobStatusService;
    }

    public void recoverStuckJobs() {

        List<Long> stuckJobIds =
                jobRepository.findStuckJobIds();

        for (Long jobId : stuckJobIds) {

            System.out.println(
                    "Recovering stuck job: " + jobId
            );

            jobStatusService.scheduleRetry(jobId);
        }
    }
    @Scheduled(fixedDelay = 60000)
    public void runRecovery() {
        recoverStuckJobs();
    }
}