package com.queuex.repository;

import com.queuex.entity.Job;
import com.queuex.enums.JobStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByStatus(JobStatus status);

    @Query(value = """
            SELECT id
            FROM jobs
            WHERE status = 'PENDING'
            AND (scheduled_at IS NULL
                 OR scheduled_at <= CURRENT_TIMESTAMP)
            ORDER BY
                CASE priority
                    WHEN 'HIGH' THEN 0
                    WHEN 'MEDIUM' THEN 1
                    ELSE 2
                END,
                created_at
            LIMIT 50
            """, nativeQuery = true)
    List<Long> findReadyJobIds();

    @Modifying
    @Query(value = """
            UPDATE jobs
            SET status = 'RUNNING',
                updated_at = CURRENT_TIMESTAMP
            WHERE id = :id
            AND status = 'PENDING'
            AND (scheduled_at IS NULL
                 OR scheduled_at <= CURRENT_TIMESTAMP)
            """, nativeQuery = true)
    int claimJob(@Param("id") Long id);

    @Query(value = """
        SELECT id
        FROM jobs
        WHERE status = 'RUNNING'
        AND updated_at < CURRENT_TIMESTAMP - INTERVAL '5 minutes'
        """, nativeQuery = true)
    List<Long> findStuckJobIds();
}