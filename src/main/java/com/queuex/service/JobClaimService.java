package com.queuex.service;

import com.queuex.repository.JobRepository;
import com.queuex.event.JobStatusChangedEvent;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class JobClaimService {

    private final JobRepository jobRepository;
    private final ApplicationEventPublisher eventPublisher;

    public JobClaimService(
            JobRepository jobRepository,
            ApplicationEventPublisher eventPublisher) {

        this.jobRepository = jobRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public boolean claimJob(Long jobId) {

        int updatedRows = jobRepository.claimJob(jobId);

        if (updatedRows == 1) {

            eventPublisher.publishEvent(
                    new JobStatusChangedEvent(jobId)
            );

            return true;
        }

        return false;
    }
}