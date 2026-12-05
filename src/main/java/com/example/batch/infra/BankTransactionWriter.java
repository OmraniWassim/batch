package com.example.batch.infra;

import com.example.batch.model.BankTransaction;
import com.example.batch.repository.BankTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.infrastructure.item.Chunk;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BankTransactionWriter implements ItemWriter<BankTransaction> {

    private  final BankTransactionRepository bankTransactionRepository;
    @Override
    public void write(Chunk<? extends BankTransaction> chunk) throws Exception {
        bankTransactionRepository.saveAll(chunk.getItems());
    }
}
