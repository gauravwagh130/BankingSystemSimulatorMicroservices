package com.banking.transactionservice.service;

import com.banking.transactionservice.exception.TransactionException;
import com.banking.transactionservice.model.Transaction;

import java.util.List;

public interface TransactionService {
    Transaction deposit(String accountNumber, double amount) throws TransactionException;
    Transaction withdraw(String accountNumber, double amount) throws TransactionException;
    Transaction transfer(String fromAccountNumber, String toAccountNumber, double amount) throws TransactionException;
    List<Transaction> getTransactionByAccountNumber(String accountNumber);
    void publishEvent(Transaction transaction);
}
