package com.queuex.service;

import com.queuex.dto.JobRequest;
import com.queuex.dto.JobResponse;
import com.queuex.entity.Job;
import com.queuex.enums.JobPriority;
import com.queuex.enums.JobStatus;
import com.queuex.exception.JobNotFoundException;
import com.queuex.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public JobResponse createJob(JobRequest jobRequest){

        Job job = new Job();

        job.setJobName(jobRequest.getJobName());
        job.setJobType(jobRequest.getJobType());
        job.setPayload(jobRequest.getPayload());

        job.setPriority(
                jobRequest.getPriority() != null
                            ? jobRequest.getPriority()
                            : JobPriority.MEDIUM
        );
        job.setStatus(JobStatus.PENDING);
        job.setRetryCount(0);
        job.setMaxRetries(3);
        job.setScheduledAt(jobRequest.getScheduledAt());

        Job savedJob = jobRepository.save(job);
        return convertToResponse(savedJob);
    }

    public List<JobResponse> getAllJobs(){
        return jobRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public JobResponse getJobById(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new JobNotFoundException(id)
                );

        return convertToResponse(job);
    }

    public List<JobResponse> getJobByStatus(JobStatus status){

        return jobRepository.findByStatus(status)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    public void deleteJob(Long id){
        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Job not found with ID: " + id)
                        );
        jobRepository.delete(job);
    }

    private JobResponse convertToResponse(Job job){

        return new JobResponse(
                job.getId(),
                job.getJobName(),
                job.getJobType(),
                job.getPayload(),
                job.getStatus(),
                job.getPriority(),
                job.getRetryCount(),
                job.getCreatedAt()
        );
    }
}
