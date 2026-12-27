package com.queuex.service;

import com.queuex.event.JobStatusChangedEvent;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class JobStatusCacheListener {

    private final JobStatusService jobStatusService;

    public JobStatusCacheListener(JobStatusService jobStatusService) {
        this.jobStatusService = jobStatusService;
    }

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void handleJobStatusChanged(JobStatusChangedEvent event) {

        jobStatusService.invalidateJobStatus(event.jobId());

        System.out.println(
                "Redis cache invalidated for Job: " + event.jobId()
        );
    }
}