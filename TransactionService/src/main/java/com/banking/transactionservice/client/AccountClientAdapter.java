package com.banking.transactionservice.client;

import com.banking.transactionservice.exception.ExternalServiceException;
import com.banking.transactionservice.model.UpdateBalanceDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AccountClientAdapter {

    private final AccountClient accountClient;
    private static final Logger logger = LoggerFactory.getLogger(AccountClientAdapter.class);
    public AccountClientAdapter(AccountClient accountClient) {
        this.accountClient = accountClient;
    }

    @CircuitBreaker(name = "accountServiceCB", fallbackMethod = "fallback")
    public void updateBalance(String accountNumber, double amount) {
        accountClient.updateBalance(accountNumber, new UpdateBalanceDto(amount));
    }

    public void fallback(String accountNumber, double amount, Throwable ex) {
        logger.error("Account service DOWN for {} : {}", accountNumber, ex.getMessage());
        throw new ExternalServiceException("Account service unavailable");
    }
}
