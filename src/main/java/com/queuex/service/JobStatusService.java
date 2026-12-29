package com.queuex.service;

import com.queuex.entity.Job;
import com.queuex.enums.JobStatus;
import com.queuex.repository.JobRepository;
import com.queuex.dto.JobStatusResponse;
import com.queuex.event.JobStatusChangedEvent;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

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

    @Transactional
    public void scheduleRetry(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        if (job.getRetryCount() < job.getMaxRetries()) {

            job.setRetryCount(job.getRetryCount() + 1);

            long delay = Math.min(
                    300,
                    (long) (5 * Math.pow(
                            2,
                            job.getRetryCount() - 1
                    ))
            );

            job.setStatus(JobStatus.PENDING);

            job.setScheduledAt(
                    LocalDateTime.now().plusSeconds(delay)
            );

        } else {

            job.setStatus(JobStatus.DEAD);

            System.out.println(
                    "Job moved to Dead Letter Queue: " + jobId
            );
        }

        jobRepository.save(job);

        eventPublisher.publishEvent(
                new JobStatusChangedEvent(jobId)
        );
    }

    @Transactional
    public void retryDeadJob(Long jobId) {

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        // Only DEAD jobs can be manually retried
        if (job.getStatus() != JobStatus.DEAD) {
            throw new IllegalStateException(
                    "Only DEAD jobs can be retried"
            );
        }

        // Reset retry count
        job.setRetryCount(0);

        // Make job available immediately
        job.setStatus(JobStatus.PENDING);

        job.setScheduledAt(null);

        jobRepository.save(job);

        // Invalidate Redis cache after transaction commits
        eventPublisher.publishEvent(
                new JobStatusChangedEvent(jobId)
        );

        System.out.println(
                "Dead job manually retried: " + jobId
        );
    }
}