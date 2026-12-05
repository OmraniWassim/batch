package com.example.batch.infra;

import com.example.batch.model.BankTransaction;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.LineMapper;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class BankTrasanctionReader implements ItemReader<BankTransaction> {



    @Override
    public BankTransaction read() throws Exception {
        FlatFileItemReader<BankTransaction> reader= new FlatFileItemReader<>(lineMapper());
        ClassPathResource resource = new ClassPathResource("data.csv");

        reader.setLinesToSkip(1);
        reader.setResource(resource);
        reader.setName("BankTransactionReader");

        return reader.read();
    }
    @Bean
    public LineMapper<BankTransaction> lineMapper() {
        DefaultLineMapper<BankTransaction> lineMapper = new DefaultLineMapper<>();
        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
        lineTokenizer.setDelimiter(",");
        lineTokenizer.setNames("id", "accountID", "strDate", "transactionDate", "transactionType", "amount");
        lineMapper.setLineTokenizer(lineTokenizer);

        BeanWrapperFieldSetMapper<BankTransaction> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(BankTransaction.class);
        lineMapper.setFieldSetMapper(fieldSetMapper);

        return lineMapper;
    }
}
