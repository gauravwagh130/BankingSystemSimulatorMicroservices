package com.banking.transactionservice.service;

import com.banking.transactionservice.client.AccountClientAdapter;
import com.banking.transactionservice.exception.TransactionException;
import com.banking.transactionservice.model.Transaction;
import com.banking.transactionservice.model.TransactionEvent;
import com.banking.transactionservice.repository.TransactionRepository;
import feign.FeignException;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class TransactionServiceImpl implements TransactionService {

    private static final Logger logger = LoggerFactory.getLogger(TransactionServiceImpl.class);
    private final SecureRandom random = new SecureRandom();
    private final TransactionRepository transactionRepository;
    private final AccountClientAdapter accountClientAdapter;

    @Autowired
    private KafkaTemplate<String, TransactionEvent> kafkaTemplate;

    public TransactionServiceImpl(TransactionRepository transactionRepository,
                                  AccountClientAdapter accountClientAdapter) {
        this.transactionRepository = transactionRepository;
        this.accountClientAdapter = accountClientAdapter;
    }
    @Transactional
    @Override
    public Transaction deposit(String accountNumber, double amount) throws TransactionException {

        logger.info("Deposit requested | account={} amount={}", accountNumber, amount);
        validateAccountNumber(accountNumber);
        validateAmount(amount);

        try {
            accountClientAdapter.updateBalance(accountNumber, amount);
            Transaction transaction = generateTransaction("DEPOSIT", amount, "SUCCESS", accountNumber, null);
            transactionRepository.save(transaction);
            if ("SUCCESS".equals(transaction.getStatus())) {
                publishEvent(transaction);
            }
            logger.info("Deposit successful | txnId={}", transaction.getTransactionId());
            return transaction;

        } catch (FeignException.NotFound ex) {
            logger.warn("Account not found | account={}", accountNumber);
            throw new TransactionException("Account not found: " + accountNumber);

        } catch (FeignException ex) {
            logger.error("Account service unavailable", ex);
            throw new TransactionException("Account service unavailable");

        }
    }


    @Transactional
    @Override
    public Transaction withdraw(String accountNumber, double amount) throws TransactionException {
        logger.info("Withdraw requested | account={} amount={}", accountNumber, amount);
        validateAccountNumber(accountNumber);
        validateAmount(amount);

        try {
            accountClientAdapter.updateBalance(accountNumber, -amount);
            Transaction transaction = generateTransaction("WITHDRAW", amount, "SUCCESS", accountNumber, null);
            transactionRepository.save(transaction);
            if ("SUCCESS".equals(transaction.getStatus())) {
                publishEvent(transaction);
            }
            logger.info("Withdraw successful | txnId={}", transaction.getTransactionId());
            return transaction;

        } catch (FeignException.NotFound ex) {
            logger.error("Withdraw failed | account={}", accountNumber, ex);
            Transaction transaction = generateTransaction("WITHDRAW", amount, "FAILED", accountNumber, null);
            transactionRepository.save(transaction);
            if ("SUCCESS".equals(transaction.getStatus())) {
                publishEvent(transaction);
            }
            throw new TransactionException("Account not found: " + accountNumber);
        }catch (FeignException ex) {
            throw new TransactionException("Account service unavailable");
        }
    }

    @Transactional
    @Override
    public Transaction transfer(String sourceAccountNumber, String destinationAccountNumber, double amount) throws TransactionException {
        logger.info("Transfer requested | from={} to={} amount={}", sourceAccountNumber, destinationAccountNumber, amount);
        validateAccountNumber(sourceAccountNumber);
        validateAccountNumber(destinationAccountNumber);
        validateAmount(amount);
        Transaction transaction = generateTransaction("TRANSFER", amount, "PENDING", sourceAccountNumber, destinationAccountNumber);
        transactionRepository.save(transaction);
        try {
            accountClientAdapter.updateBalance(sourceAccountNumber, -amount);
            try {
                accountClientAdapter.updateBalance(destinationAccountNumber, amount);
                transaction.setStatus("SUCCESS");
                transactionRepository.save(transaction);
                if ("SUCCESS".equals(transaction.getStatus())) {
                    publishEvent(transaction);
                }
                logger.info("Transfer successful | txnId={}", transaction.getTransactionId());
                return transaction;

            } catch (FeignException creditEx) {
                accountClientAdapter.updateBalance(sourceAccountNumber, amount);
                transaction.setStatus("FAILED");
                transactionRepository.save(transaction);
                if ("SUCCESS".equals(transaction.getStatus())) {
                    publishEvent(transaction);
                }
                logger.error("Transfer failed during credit, refunded | txnId={}", transaction.getTransactionId(), creditEx);
                throw new TransactionException("Credit failed. Amount refunded.");
            }

        } catch (FeignException.NotFound ex) {
            throw new TransactionException("Account not found");

        } catch (FeignException ex) {
            throw new TransactionException("Account service unavailable");
        }
    }
    @Override
    public List<Transaction> getTransactionByAccountNumber(String accountNumber) {
        logger.info("Fetching transactions | account={}", accountNumber);
        return transactionRepository.findBySourceAccountOrDestinationAccount(accountNumber, accountNumber);
    }


    @Override
    @Async
    @Retry(name = "kafkaRetry")
    public void publishEvent(Transaction transaction) {
        TransactionEvent event = new TransactionEvent();
        event.setTransactionId(transaction.getTransactionId());
        event.setType(transaction.getType());
        event.setAccountNumber(transaction.getSourceAccount());
        event.setAmount(transaction.getAmount());
        event.setStatus(transaction.getStatus());

        kafkaTemplate.send(
                MessageBuilder.withPayload(event)
                        .setHeader(KafkaHeaders.TOPIC, "transaction-events")
                        .setHeader(KafkaHeaders.KEY, transaction.getTransactionId())
                        .setHeader("correlationId", MDC.get("correlationId"))
                        .build()
        );

        logger.info("Kafka event published | txnId={}", transaction.getTransactionId());
    }

    private String generateTransactionId() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int rand = random.nextInt(900) + 100;
        return "TXN-" + date + "-" + rand;
    }

    private Transaction generateTransaction(String type, Double amount, String status, String sourceAccount, String destinationAccount) {

        Transaction transaction = new Transaction();
        transaction.setTransactionId(generateTransactionId());
        transaction.setType(type);
        transaction.setAmount(amount);
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setStatus(status);
        transaction.setSourceAccount(sourceAccount);
        transaction.setDestinationAccount(destinationAccount);
        return transaction;
    }

    private void validateAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number must not be null or empty");
        }
    }

    private void validateAmount(Double amount) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Amount must not be null or zero");
        }
    }
}
