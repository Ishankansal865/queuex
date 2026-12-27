package com.queuex.service;

import com.queuex.entity.Job;
import com.queuex.enums.JobStatus;
import com.queuex.repository.JobRepository;
import com.queuex.dto.JobStatusResponse;
import com.queuex.event.JobStatusChangedEvent;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobStatusService {

    private final JobRepository jobRepository;
    private final RedisService redisService;
    private final ApplicationEventPublisher eventPublisher;

    public JobStatusService(
            JobRepository jobRepository,
            RedisService redisService,
            ApplicationEventPublisher eventPublisher) {

        this.jobRepository = jobRepository;
        this.redisService = redisService;
        this.eventPublisher = eventPublisher;
    }

    private String getRedisKey(Long jobId) {
        return "queuex:job:status:" + jobId;
    }

    // Read job status using Cache-Aside
    public JobStatusResponse getJobStatus(Long jobId) {

        String key = getRedisKey(jobId);

        String cachedStatus = redisService.get(key);

        if (cachedStatus != null) {

            System.out.println("Cache HIT: " + jobId);

            return new JobStatusResponse(
                    jobId,
                    cachedStatus,
                    "REDIS"
            );
        }

        System.out.println("Cache MISS: " + jobId);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        String status = job.getStatus().name();

        redisService.saveWithExpiry(key, status, 300);

        return new JobStatusResponse(
                jobId,
                status,
                "POSTGRESQL"
        );
    }

    // Update PostgreSQL and publish an event
    @Transactional
    public void updateStatus(Long jobId, JobStatus status) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        job.setStatus(status);

        jobRepository.save(job);

        // Publish event inside the transaction
        eventPublisher.publishEvent(
                new JobStatusChangedEvent(jobId)
        );
    }

    // Delete cached status
    public void invalidateJobStatus(Long jobId) {

        redisService.delete(getRedisKey(jobId));

        System.out.println(
                "Cache invalidated for Job: " + jobId
        );
    }

    public void removeJobStatus(Long jobId) {
        invalidateJobStatus(jobId);
    }
}