package com.queuex.dto;

import com.queuex.enums.JobPriority;
import com.queuex.enums.JobStatus;

import java.time.LocalDateTime;

public class JobResponse {

    private Long id;
    private String jobName;
    private String jobType;
    private String payload;
    private JobStatus status;
    private JobPriority priority;
    private Integer retryCount;
    private LocalDateTime createdAt;

    public JobResponse(Long id, String jobName, String jobType,
                       String payload, JobStatus status,
                       JobPriority priority, Integer retryCount,
                       LocalDateTime createdAt) {

        this.id = id;
        this.jobName = jobName;
        this.jobType = jobType;
        this.payload = payload;
        this.status = status;
        this.priority = priority;
        this.retryCount = retryCount;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getJobName() {
        return jobName;
    }

    public String getJobType() {
        return jobType;
    }

    public String getPayload() {
        return payload;
    }

    public JobStatus getStatus() {
        return status;
    }

    public JobPriority getPriority() {
        return priority;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}