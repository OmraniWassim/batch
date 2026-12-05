package com.example.batch.endpoint;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/batch")
public class BatchController {

    private final JobOperator jobOperator;
    private final Job bankTransactionJob;

    public BatchController(JobOperator jobOperator, Job bankTransactionJob) {
        this.jobOperator = jobOperator;
        this.bankTransactionJob = bankTransactionJob;
    }

    @PostMapping("/run")
    public ResponseEntity<BatchRunResponse> runBankTransactionJob() throws Exception {
        var parameters = new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobOperator.start(bankTransactionJob, parameters);
        var response = new BatchRunResponse(
                execution.getId(),
                execution.getStatus().name());
        return ResponseEntity.ok(response);
    }

    public record BatchRunResponse(Long executionId, String status) {
    }
}