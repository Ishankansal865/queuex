package com.queuex.service;

import com.queuex.entity.Job;
import com.queuex.enums.JobStatus;
import com.queuex.repository.JobRepository;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.Executor;

@Service
public class JobProcessingService {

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

            System.out.println(
                    Thread.currentThread().getName()
                            + " processing Job: " + jobId
            );

            // Execute actual job
            jobExecutor.execute(job);

            // Update PostgreSQL and publish cache invalidation event
            jobStatusService.updateStatus(
                    jobId,
                    JobStatus.COMPLETED
            );

            System.out.println(
                    "Job completed successfully: " + jobId
            );

        } catch (Exception e) {

            System.out.println(
                    "Job failed: " + jobId
                            + " Error: " + e.getMessage()
            );

            try {

                // Update PostgreSQL and publish cache invalidation event
                jobStatusService.updateStatus(
                        jobId,
                        JobStatus.FAILED
                );

            } catch (Exception updateException) {

                System.out.println(
                        "Could not update failed status for Job: "
                                + jobId
                                + " Error: "
                                + updateException.getMessage()
                );
            }
        }
    }
}