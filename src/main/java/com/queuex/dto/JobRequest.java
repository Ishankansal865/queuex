package com.queuex.dto;

import jakarta.validation.constraints.NotBlank;
import com.queuex.enums.JobPriority;

import java.time.LocalDateTime;

public class JobRequest {
    @NotBlank(message = "Job name is required")
    private String jobName;

    @NotBlank(message = "Job type is required")
    private String jobType;

    private String payload;

    private JobPriority priority;

    private LocalDateTime scheduledAt;

    public String getJobName() {
        return jobName;
    }

    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public JobPriority getPriority() {
        return priority;
    }

    public void setPriority(JobPriority priority) {
        this.priority = priority;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }
}
