package com.example.batch.model;

import java.math.BigDecimal;

public record BankTransactionInput(Long transactionId,
                                   long accountNumber,
                                   String transactionDate,
                                   String transactionType,
                                   BigDecimal transactionAmount)  {
}
