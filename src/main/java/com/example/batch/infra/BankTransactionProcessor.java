package com.example.batch.infra;

import com.example.batch.model.BankTransaction;
import org.jspecify.annotations.Nullable;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
@Component
public class BankTransactionProcessor  implements ItemProcessor<BankTransaction, BankTransaction> {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy-HH:mm");
    @Override
    public @Nullable BankTransaction process(BankTransaction bankTransaction) throws Exception {
        LocalDateTime parsedDate = LocalDateTime.parse(
                bankTransaction.getStrDate(),
                DATE_FORMAT
        );

        Date transactionDate = Date.from(
                parsedDate.atZone(ZoneId.systemDefault()).toInstant()
        );

        bankTransaction.setTransactionDate(transactionDate);
        return bankTransaction;
    }
}
