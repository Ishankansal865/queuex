package com.queuex.service;

import com.queuex.entity.Job;
import com.queuex.enums.JobStatus;
import com.queuex.repository.JobRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Executor;

@Service
public class JobProcessingService {

    private static final Logger log =
            LoggerFactory.getLogger(JobProcessingService.class);

    private final JobRepository jobRepository;
    private final JobClaimService jobClaimService;
    private final JobExecutor jobExecutor;
    private final JobStatusService jobStatusService;
    private final Executor executor;

    public JobProcessingService(
            JobRepository jobRepository,
            JobClaimService jobClaimService,
            JobExecutor jobExecutor,
            JobStatusService jobStatusService,
            @Qualifier("jobTaskExecutor") Executor executor) {

        this.jobRepository = jobRepository;
        this.jobClaimService = jobClaimService;
        this.jobExecutor = jobExecutor;
        this.jobStatusService = jobStatusService;
        this.executor = executor;
    }

    // Find and submit pending jobs for processing
    public void processPendingJobs() {

        List<Long> jobIds = jobRepository.findReadyJobIds();

        for (Long jobId : jobIds) {

            // Atomically claim the job
            boolean claimed = jobClaimService.claimJob(jobId);

            if (claimed) {

                // Execute job asynchronously
                executor.execute(() -> processJob(jobId));

            }
        }
    }

    // Execute an individual job
    public void processJob(Long jobId) {

        try {

            Job job = jobRepository.findById(jobId)
                    .orElseThrow(() ->
                            new RuntimeException("Job not found"));

            log.info(
                    "Processing job: {} using thread: {}",
                    jobId,
                    Thread.currentThread().getName()
            );

            // Execute actual job
            jobExecutor.execute(job);

            // Update PostgreSQL and publish cache invalidation event
            jobStatusService.updateStatus(
                    jobId,
                    JobStatus.COMPLETED
            );

            log.info("Job completed successfully: {}", jobId);

        } catch (Exception e) {

            log.error("Job failed: {}", jobId, e);

            try {

                jobStatusService.scheduleRetry(jobId);

                log.warn("Retry scheduled for job: {}", jobId);

            } catch (Exception updateException) {

                log.error(
                        "Could not schedule retry for job: {}",
                        jobId,
                        updateException
                );

            }
        }
    }
}