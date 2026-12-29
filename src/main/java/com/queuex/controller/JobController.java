package com.queuex.controller;

import com.queuex.dto.JobRequest;
import com.queuex.dto.JobResponse;
import com.queuex.dto.JobStatusResponse;
import com.queuex.entity.Job;
import com.queuex.enums.JobStatus;
import com.queuex.repository.JobRepository;
import com.queuex.service.JobService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.queuex.service.JobStatusService;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;
    private final JobStatusService jobStatusService;
    private final JobRepository jobRepository;

    public JobController(
            JobService jobService,
            JobStatusService jobStatusService,
            JobRepository jobRepository) {

        this.jobService = jobService;
        this.jobStatusService = jobStatusService;
        this.jobRepository = jobRepository;
    }

    // Get Job Status using Redis
    @GetMapping("/{id}/status")
    public JobStatusResponse getJobStatus(
            @PathVariable Long id) {

        return jobStatusService.getJobStatus(id);
    }

    // Create Job
    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @Valid @RequestBody JobRequest request) {

        JobResponse response = jobService.createJob(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Get All Jobs
    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {

        return ResponseEntity.ok(jobService.getAllJobs());
    }

    // Get Job By ID
    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJobById(
            @PathVariable Long id) {

        return ResponseEntity.ok(jobService.getJobById(id));
    }

    // Get Jobs By Status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<JobResponse>> getJobsByStatus(
            @PathVariable JobStatus status) {

        return ResponseEntity.ok(jobService.getJobByStatus(status));
    }

    // Delete Job
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(
            @PathVariable Long id) {

        jobService.deleteJob(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dead")
    public List<Job> getDeadJobs() {

        return jobRepository.findByStatus(JobStatus.DEAD);
    }

    @PostMapping("/{jobId}/retry")
    public ResponseEntity<String> retryJob(
            @PathVariable Long jobId) {

        jobStatusService.retryDeadJob(jobId);

        return ResponseEntity.ok(
                "Job successfully moved to PENDING"
        );
    }
}