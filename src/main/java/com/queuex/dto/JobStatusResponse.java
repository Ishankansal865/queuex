package com.queuex.dto;

public class JobStatusResponse {

    private Long jobId;
    private String status;
    private String source;

    public JobStatusResponse(Long jobId, String status, String source) {
        this.jobId = jobId;
        this.status = status;
        this.source = source;
    }

    public Long getJobId() {
        return jobId;
    }

    public String getStatus() {
        return status;
    }

    public String getSource() {
        return source;
    }
}