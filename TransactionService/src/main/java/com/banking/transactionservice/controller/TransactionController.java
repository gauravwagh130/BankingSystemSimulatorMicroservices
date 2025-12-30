package com.banking.transactionservice.controller;

import com.banking.transactionservice.exception.TransactionException;
import com.banking.transactionservice.model.DepositRequestDto;
import com.banking.transactionservice.model.Transaction;
import com.banking.transactionservice.model.TransferRequestDto;
import com.banking.transactionservice.service.TransactionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<Transaction> deposit(@Valid @RequestBody DepositRequestDto dto) throws TransactionException {
        logger.info("Deposit API called | account={} amount={}", dto.getAccountNumber(), dto.getAmount());
        Transaction txn = transactionService.deposit(dto.getAccountNumber(), dto.getAmount());
        logger.info("Deposit API success | txnId={}", txn.getTransactionId());
        return ResponseEntity.ok(txn);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Transaction> withdraw(@Valid @RequestBody DepositRequestDto dto) throws TransactionException {
        logger.info("Withdraw API called | account={} amount={}", dto.getAccountNumber(), dto.getAmount());
        Transaction txn = transactionService.withdraw(dto.getAccountNumber(), dto.getAmount());
        logger.info("Withdraw API completed | txnId={} status={}", txn.getTransactionId(), txn.getStatus());
        return ResponseEntity.ok(txn);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(@Valid @RequestBody TransferRequestDto dto)
            throws TransactionException {
        logger.info("Transfer API called | from={} to={} amount={}", dto.getSourceAccountNumber(), dto.getDestinationAccountNumber(), dto.getAmount());
        Transaction txn = transactionService.transfer(
                dto.getSourceAccountNumber(),
                dto.getDestinationAccountNumber(),
                dto.getAmount());
        logger.info("Transfer API success | txnId={} status={}", txn.getTransactionId(), txn.getStatus());
        return ResponseEntity.ok(txn);
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<List<Transaction>> getTransactionByAccountNumber(@PathVariable String accountNumber) {
        logger.info("Fetch transactions API called | account={}", accountNumber);
        List<Transaction> transactions = transactionService.getTransactionByAccountNumber(accountNumber);
        logger.info("Transactions fetched | account={} count={}", accountNumber, transactions.size());
        return ResponseEntity.ok(transactions);
    }
}
