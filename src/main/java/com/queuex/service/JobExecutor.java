package com.queuex.service;

import com.queuex.entity.Job;
import com.queuex.enums.JobStatus;
import org.springframework.stereotype.Component;

@Component
public class JobExecutor {

    public void execute(Job job) {

        System.out.println("Executing Job ID: " + job.getId());

        switch (job.getJobType()) {

            case "EMAIL":
                sendEmail(job);
                break;

            case "REPORT":
                generateReport(job);
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported job type: " + job.getJobType()
                );
        }
        throw new RuntimeException("Testing retry mechanism");
    }

    private void sendEmail(Job job) {

        System.out.println(
                "Sending email for job: " + job.getJobName()
        );

        // Simulate email processing
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Email execution interrupted", e);
        }

        System.out.println("Email sent successfully!");
    }

    private void generateReport(Job job) {

        System.out.println(
                "Generating report: " + job.getJobName()
        );

        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Report execution interrupted", e);
        }

        System.out.println("Report generated successfully!");
    }


}