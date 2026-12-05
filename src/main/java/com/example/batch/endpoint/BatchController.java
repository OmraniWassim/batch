package com.example.batch.endpoint;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/batch")
public class BatchController {

    private final JobOperator jobOperator;
    private final Job bankTransactionJob;
    private final Job deleteTransactionsJob;

    public BatchController(
            JobOperator jobOperator,
            @Qualifier("bankTransactionJob") Job bankTransactionJob,
            @Qualifier("deleteTransactionsJob") Job deleteTransactionsJob) {
        this.jobOperator = jobOperator;
        this.bankTransactionJob = bankTransactionJob;
        this.deleteTransactionsJob = deleteTransactionsJob;
    }

    @PostMapping("/run")
    public ResponseEntity<BatchRunResponse> runBankTransactionJob() throws Exception {
        var parameters = new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobOperator.start(bankTransactionJob, parameters);
        return ResponseEntity.ok(new BatchRunResponse(
                execution.getId(),
                execution.getStatus().name()));
    }

    @PostMapping("/delete-transactions")
    public ResponseEntity<BatchRunResponse> deleteTransactions() throws Exception {
        var parameters = new JobParametersBuilder()
                .addLong("run.id", System.currentTimeMillis())
                .toJobParameters();

        JobExecution execution = jobOperator.start(deleteTransactionsJob, parameters);
        return ResponseEntity.ok(new BatchRunResponse(
                execution.getId(),
                execution.getStatus().name()));
    }

    public record BatchRunResponse(Long executionId, String status) {
    }
}