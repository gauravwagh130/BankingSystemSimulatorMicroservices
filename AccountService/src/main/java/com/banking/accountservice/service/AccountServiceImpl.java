package com.banking.accountservice.service;

import com.banking.accountservice.exception.AccountNotFoundException;
import com.banking.accountservice.exception.InsufficientBalanceException;
import com.banking.accountservice.model.Account;
import com.banking.accountservice.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {
    private static final Logger logger = LoggerFactory.getLogger(AccountServiceImpl.class);
    public static final SecureRandom random = new SecureRandom();
    private final AccountRepository accountRepository;
    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public Account createAccount(String holderName) {
        logger.info("Request received to create account for holderName={}", holderName);
        if (holderName == null || holderName.trim().isEmpty()) {
            logger.warn("Create account failed: holderName is empty");
            throw new IllegalArgumentException("holderName cannot be null or empty");
        }
        String accNo = generateAccountNumber(holderName);
        Account account = new Account();
        account.setAccountNumber(accNo);
        account.setHolderName(holderName);
        account.setBalance(0.0);
        account.setStatus("ACTIVE");
        account.setCreatedAt(LocalDateTime.now());
        accountRepository.save(account);
        logger.info("Account created successfully. accountNumber={}", accNo);
        return account;
    }

    public Account getAccountByAccountNumber(String accountNumber) {
        logger.info("Fetching account details for accountNumber={}", accountNumber);
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> {
                    logger.error("Account not found for accountNumber={}", accountNumber);
                    return new AccountNotFoundException(
                            "Account not found: " + accountNumber
                    );
                });
    }

    @Override
    public Account updateBalance(String accountNumber, double amount) {
        logger.info("Updating balance. accountNumber={}, amount={}", accountNumber, amount);
        Account account = getAccountByAccountNumber(accountNumber);
        validateAccountActive(account);
        if (amount < 0 && account.getBalance() + amount < 0) {
            logger.error("Insufficient balance. accountNumber={}, balance={}, requestedDeduction={}", accountNumber, account.getBalance(), amount);
            throw new InsufficientBalanceException("Insufficient balance. Available: " + account.getBalance());
        }
        account.setBalance(account.getBalance() + amount);
        accountRepository.save(account);
        logger.info(
                "Balance updated successfully. accountNumber={}, newBalance={}",
                accountNumber, account.getBalance()
        );
        return account;
    }

    @Override
    public Account updateStatus(String accountNumber, String status) {
        logger.info("Updating account status. accountNumber={}, newStatus={}", accountNumber, status);
        Account account = getAccountByAccountNumber(accountNumber);
        account.setStatus(status);
        accountRepository.save(account);
        logger.info("Account status updated successfully. accountNumber={}, status={}", accountNumber, status);
        return account;
    }

    @Override
    public List<Account> getAllAccounts() {
        logger.info("Fetching all accounts");
        return accountRepository.findAll();
//        return List.of();
    }

    private String generateAccountNumber(String holderName) {
        String initials = Arrays.stream(holderName.trim().split("\\s"))
                .map(s -> s.substring(0, 1).toUpperCase())
                .collect(Collectors.joining());
        int number = random.nextInt(9000) + 1000;
        String accountNumber = initials + number;
        logger.debug("Generated accountNumber={} for holderName={}", accountNumber, holderName);
        return accountNumber;
    }
    private void validateAccountActive(Account acc) {
        if (!"ACTIVE".equalsIgnoreCase(acc.getStatus())) {
            throw new IllegalArgumentException(
                    "Account is not ACTIVE: " + acc.getAccountNumber());
        }
    }
}
