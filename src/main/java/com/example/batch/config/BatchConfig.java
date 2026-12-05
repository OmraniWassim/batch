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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
//@EnableBatchProcessing
//@EnableJdbcJobRepository
public class BatchConfig {

    private static final Logger log = LoggerFactory.getLogger(BatchConfig.class);

    @Bean
    public ThreadPoolTaskExecutor batchTaskExecutor() {
        var executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(1000);
        executor.setThreadNamePrefix("batch-worker-");
        executor.setWaitForTasksToCompleteOnShutdown(true);
        return executor;
    }

    @Bean
    public Step bankTransactionStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<BankTransactionInput> bankTransactionReader,
            BankTransactionProcessor bankTransactionProcessor,
            BankTransactionWriter bankTransactionWriter,
            ThreadPoolTaskExecutor batchTaskExecutor) {

        return new StepBuilder("bankTransactionStep", jobRepository)
                .<BankTransactionInput, BankTransaction>chunk(1000)
                .transactionManager(transactionManager)
                .reader(bankTransactionReader)
                .processor(bankTransactionProcessor)
                .writer(bankTransactionWriter)
                .taskExecutor(batchTaskExecutor)
                .build();
    }

    @Bean
    public Job bankTransactionJob(
            JobRepository jobRepository,
            Step bankTransactionStep,
            Step applyDiscountStep,
            Step logImportFailureStep) {
        return new JobBuilder("bankTransactionJob", jobRepository)
                .start(bankTransactionStep)
                .on("COMPLETED").to(applyDiscountStep)
                .from(bankTransactionStep).on("FAILED").to(logImportFailureStep)
                .from(applyDiscountStep).on("*").end()
                .from(logImportFailureStep).on("*").fail()
                .end()
                .build();
    }

    @Bean
    public Step applyDiscountStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            BankTransactionRepository repository) {

        return new StepBuilder("applyDiscountStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    int updatedRows = repository.applyTenPercentDiscountToAll();
                    log.info("Applied 10% discount to {} bank transaction(s).", updatedRows);
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Step logImportFailureStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager) {

        return new StepBuilder("logImportFailureStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    var jobExecution = chunkContext.getStepContext()
                            .getStepExecution()
                            .getJobExecution();

                    var importExecution = jobExecution.getStepExecutions().stream()
                            .filter(stepExecution -> stepExecution.getStepName().equals("bankTransactionStep"))
                            .findFirst()
                            .orElse(null);

                    if (importExecution != null && !importExecution.getFailureExceptions().isEmpty()) {
                        Throwable failure = importExecution.getFailureExceptions().get(0);
                        log.error("Bank transaction import failed: {}", failure.getMessage(), failure);
                    } else {
                        log.error("Bank transaction import failed. No exception details were recorded.");
                    }

                    return RepeatStatus.FINISHED;
                }, transactionManager)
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
