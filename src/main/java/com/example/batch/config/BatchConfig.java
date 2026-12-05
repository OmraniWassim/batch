package com.example.batch.config;

import com.example.batch.infra.BankTransactionProcessor;
import com.example.batch.infra.BankTransactionWriter;
import com.example.batch.model.BankTransaction;
import com.example.batch.model.BankTransactionInput;
import com.example.batch.repository.BankTransactionRepository;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.EnableJdbcJobRepository;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
//@EnableBatchProcessing
//@EnableJdbcJobRepository
public class BatchConfig {

    @Bean
    public Step bankTransactionStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<BankTransactionInput> bankTransactionReader,
            BankTransactionProcessor bankTransactionProcessor,
            BankTransactionWriter bankTransactionWriter) {

        return new StepBuilder("bankTransactionStep", jobRepository)
                .<BankTransactionInput, BankTransaction>chunk(100)
                .transactionManager(transactionManager)
                .reader(bankTransactionReader)
                .processor(bankTransactionProcessor)
                .writer(bankTransactionWriter)
                .build();
    }

    @Bean
    public Job bankTransactionJob(
            JobRepository jobRepository,
            Step bankTransactionStep) {
        return new JobBuilder("bankTransactionJob", jobRepository)
                .start(bankTransactionStep)
                .build();
    }

    @Bean
    public Step deleteTransactionsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            BankTransactionRepository repository) {

        return new StepBuilder("deleteTransactionsStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    repository.deleteAllInBatch();
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Job deleteTransactionsJob(
            JobRepository jobRepository,
            Step deleteTransactionsStep) {
        return new JobBuilder("deleteTransactionsJob", jobRepository)
                .start(deleteTransactionsStep)
                .build();
    }
}