package com.example.batch.infra;

import com.example.batch.model.BankTransactionInput;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.LineMapper;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

@Configuration
public class BankTransactionReaderConfig {
    @Bean
    public FlatFileItemReader<BankTransactionInput> bankTransactionReader(
            LineMapper<BankTransactionInput> bankTransactionLineMapper) {
        var reader = new FlatFileItemReader<BankTransactionInput>(bankTransactionLineMapper);
        reader.setName("bankTransactionReader");
        reader.setResource(new ClassPathResource("data.csv"));
        reader.setLinesToSkip(1);
        reader.setStrict(false);
        return reader;
    }
    @Bean
    public LineMapper<BankTransactionInput> bankTransactionLineMapper() {
        var tokenizer = new DelimitedLineTokenizer();
        tokenizer.setDelimiter(",");
        tokenizer.setNames(
                "transaction_id",
                "account_number",
                "transaction_date",
                "transaction_type",
                "transaction_amount");
        tokenizer.setStrict(true);

        var lineMapper = new DefaultLineMapper<BankTransactionInput>();
        lineMapper.setLineTokenizer(tokenizer);
        lineMapper.setFieldSetMapper(fields -> new BankTransactionInput(
                fields.readLong("transaction_id"),
                fields.readLong("account_number"),
                fields.readString("transaction_date"),
                fields.readString("transaction_type"),
                fields.readBigDecimal("transaction_amount")));
        return lineMapper;
    }

    
}