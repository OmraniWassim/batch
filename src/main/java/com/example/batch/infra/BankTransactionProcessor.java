package com.example.batch.infra;

import com.example.batch.model.BankTransaction;
import com.example.batch.model.BankTransactionInput;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Component
public class BankTransactionProcessor
        implements ItemProcessor<BankTransactionInput, BankTransaction> {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy-HH:mm");

    @Override
    public BankTransaction process(BankTransactionInput input) {
        LocalDateTime parsedDate = LocalDateTime.parse(
                input.transactionDate(), DATE_FORMAT);

        BankTransaction transaction = new BankTransaction();
        transaction.setAccountID(input.accountNumber());
        transaction.setStrDate(input.transactionDate());
        transaction.setTransactionDate(Date.from(
                parsedDate.atZone(ZoneId.systemDefault()).toInstant()));
        transaction.setTransactionType(input.transactionType());
        transaction.setAmount(input.transactionAmount().doubleValue()*0.98);

        return transaction;
    }
}